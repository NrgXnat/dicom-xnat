/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.CatalogBuilder
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */


package org.nrg.dcm.xnat;

import com.google.common.base.Supplier;
import com.google.common.collect.*;
import org.nrg.attr.ExtAttrDef;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.Utils;
import org.nrg.attr.Utils.NotRootDir;
import org.nrg.dcm.AttrAdapter;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.DicomMetadataStore;
import org.nrg.dcm.SOPModel;
import org.nrg.session.SessionBuilder;
import org.nrg.ulog.MicroLog;
import org.nrg.xdat.bean.CatDcmcatalogBean;
import org.nrg.xdat.bean.CatDcmentryBean;
import org.nrg.xdat.bean.XnatResourcecatalogBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.Callable;

/**
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 */
public class CatalogBuilder implements Callable<Map<File, AbstractMap.SimpleEntry<XnatResourcecatalogBean, CatDcmcatalogBean>>> {
    public static final String RESOURCE_LABEL_DICOM       = "DICOM";
    public static final String RESOURCE_LABEL_SECONDARY   = "secondary";
    public static final String RESOURCE_FORMAT            = "DICOM";
    public static final String RESOURCE_CONTENT           = "RAW";
    public static final String RESOURCE_CONTENT_SECONDARY = "secondary";
    public static final String SCANS_DIR                  = "SCANS";

    private static final Map<?, String> EMPTY_CONSTRAINTS = Collections.emptyMap();
    private static final String XNAT_GENERATED_SCAN_PATH_REGEX = ".*" + File.separator + SCANS_DIR + File.separator +
            "[^" + File.separator + "]+" + File.separator + RESOURCE_LABEL_DICOM;

    private final Logger logger = LoggerFactory.getLogger(CatalogBuilder.class);
    private final String             id;
    private final MicroLog           log;
    private final DicomMetadataStore store;
    private final File               root;
    private final boolean            shouldLoadFiles;
    private final Map<Object, String> constraints = Maps.newLinkedHashMap();

    private Integer nFrames = null;

    public CatalogBuilder(final String id, final MicroLog log,
                          final DicomMetadataStore store, final File root,
                          final Map<?, String> constraints,
                          final boolean shouldLoadFiles) {
        this.id = id;
        this.log = log;
        this.store = store;
        this.root = root;
        if (null != constraints) {
            this.constraints.putAll(constraints);
        }
        this.shouldLoadFiles = shouldLoadFiles;
    }

    public CatalogBuilder(final String id, final MicroLog log,
                          final DicomMetadataStore store, final File root,
                          final boolean shouldLoadFiles) {
        this(id, log, store, root, EMPTY_CONSTRAINTS, shouldLoadFiles);
    }

    public CatalogBuilder(final String id, final MicroLog log,
                          final DicomMetadataStore store, final File root,
                          final Map<?, String> constraints) {
        this(id, log, store, root, constraints, false);
    }

    private static ListMultimap<URI, ExtAttrValue> getSortedFileValues(final DicomMetadataStore store, final Map<?, String> constraints)
            throws IOException, SQLException {
        final AttrAdapter fileAttrs = new AttrAdapter(store, constraints);
        fileAttrs.add(ImageFileAttributes.get());
        final ListMultimap<URI, ExtAttrValue> unsorted = fileAttrs.getValuesForResources();
        if (unsorted.isEmpty()) {
            throw new FileNotFoundException("scan contains no image files");
        }
        final ListMultimap<URI, ExtAttrValue> sorted = Multimaps.newListMultimap(
                new TreeMap<URI, Collection<ExtAttrValue>>(new ImageURIComparator(unsorted)),
                new Supplier<List<ExtAttrValue>>() {
                    public List<ExtAttrValue> get() {
                        return Lists.newArrayList();
                    }
                });
        sorted.putAll(unsorted);
        return ArrayListMultimap.create(sorted);
    }

    private List<ExtAttrValue> getCatalogValues(final Map<?, String> constraints) throws IOException {
        final AttrAdapter catalogAttrs = new AttrAdapter(store, constraints);
        catalogAttrs.add(CatalogAttributes.get());
        final Map<ExtAttrDef<DicomAttributeIndex>, Throwable> catalogFailures = Maps.newHashMap();
        final List<ExtAttrValue> catalogValues = SessionBuilder.getValues(catalogAttrs, catalogFailures);
        for (final Map.Entry<ExtAttrDef<DicomAttributeIndex>, Throwable> me : catalogFailures.entrySet()) {
            DICOMSessionBuilder.report(id, me.getKey(), me.getValue(), log);
        }
        return catalogValues;
    }

    public int getFrameCount() {
        if (null == nFrames) {
            throw new IllegalStateException("frame count not ready");
        } else {
            return nFrames;
        }
    }

    public Map<File, AbstractMap.SimpleEntry<XnatResourcecatalogBean, CatDcmcatalogBean>> call() throws IOException, SQLException {
        if (shouldLoadFiles) {
            final Map<String, String> addCols = Collections.singletonMap(SOPModel.XNAT_SCAN_COLUMN, id);
            store.add(Collections.singleton(root.toURI()), addCols);
            constraints.putAll(addCols);
        }

        final ListMultimap<URI, ExtAttrValue> fileValues = getSortedFileValues(store, constraints);
        final List<ExtAttrValue> catalogValues = getCatalogValues(constraints);

        // Build the catalog beans and resource records.
        final Map<File, AbstractMap.SimpleEntry<XnatResourcecatalogBean, CatDcmcatalogBean>> catalogFileMap = new HashMap<>();
        try {
            final CatDcmcatalogBean catalog = new CatDcmcatalogBean();
            // Add an entry for each file to the catalog, and count total number of frames (z dimension)
            final Collection<URI> secondaryFiles = Lists.newArrayList();
            nFrames = 0;
            File primaryCatalogLocation = null;
            File secondaryCatalogLocation = null;
            synchronized (MUTEX) {
                for (final URI uri : fileValues.keySet()) {
                    final File file = new File(uri);
                    final List<ExtAttrValue> values = fileValues.get(uri);
                    final ExtAttrValue sopAttr = values.remove(0);
                    assert ImageFileAttributes.SOPClassUID.equals(sopAttr.getName()) : "expected SOP Class UID, found " + sopAttr;
                    final String fileSOPClass = sopAttr.getText();
                    if (SOPModel.isPrimaryImagingSOP(fileSOPClass)) {
                        primaryCatalogLocation = fixLocation(file, primaryCatalogLocation, true);
                        int frames = 1;        // one frame per file unless otherwise specified
                        final CatDcmentryBean entry = new CatDcmentryBean();
                        for (final ExtAttrValue val : SessionBuilder.setValues(entry, values, ImageFileAttributes.SOPClassUID, "URI", "numFrames")) {
                            if (ImageFileAttributes.SOPClassUID.equals(val.getName())) {
                                // ignore; we're done with this attribute
                                logger.debug("Done processing {}", val.getName());
                            } else if ("URI".equals(val.getName())) {
                                try {
                                    entry.setUri(Utils.getRelativeURI(root, file));
                                } catch (NotRootDir e) {
                                    logger.error("session directory {} not root for image file {}", root, uri, e);
                                }
                            } else if ("numFrames".equals(val.getName())) {
                                try {
                                    frames = Integer.parseInt(val.getText());
                                } catch (NumberFormatException e) {
                                    logger.warn("invalid frame count value {} in {}", val.getText(), uri);
                                }
                            } else {
                                logger.warn("unexpected file attribute {}", val);
                            }
                        }
                        catalog.addEntries_entry(entry);
                        nFrames += frames;
                    } else {
                        secondaryCatalogLocation = fixLocation(file, secondaryCatalogLocation, false);
                        secondaryFiles.add(uri);
                    }
                }
            }
            if (nFrames > 0) {
                // There are some primary imaging data in this scan, so fill out
                // the primary catalog and build a resource for it.
                for (final ExtAttrValue val : SessionBuilder.setValues(catalog, catalogValues, "dimensions")) {
                    if (!"dimensions".equals(val.getName())) {
                        logger.warn("unexpected attribute {}", val);
                    }
                    // "dimensions" is set in both the series and the catalog.
                    // It's attributes-only and contains only "x" and "y";
                    // "z" must be computed from individual DICOM objects.
                    catalog.setDimensions_x(val.getAttrs().get("x"));
                    catalog.setDimensions_y(val.getAttrs().get("y"));
                }
                catalog.setDimensions_z(nFrames);

                final XnatResourcecatalogBean resource = new XnatResourcecatalogBean();
                resource.setLabel(RESOURCE_LABEL_DICOM);
                resource.setFormat(RESOURCE_FORMAT);
                resource.setContent(RESOURCE_CONTENT);

                catalogFileMap.put(primaryCatalogLocation, new AbstractMap.SimpleEntry<>(resource, catalog));
            }

            // We might have some secondary files (i.e., those with different SOP class)
            // in the series as well
            if (!secondaryFiles.isEmpty()) {
                final CatDcmcatalogBean secondary = new CatDcmcatalogBean();
                for (final URI uri : secondaryFiles) {
                    final CatDcmentryBean entry = new CatDcmentryBean();
                    for (final ExtAttrValue val : SessionBuilder.setValues(entry, fileValues.get(uri), "URI", "instanceNumber", "numFrames")) {
                        if ("URI".equals(val.getName())) {
                            try {
                                entry.setUri(Utils.getRelativeURI(root, new File(uri)));
                            } catch (NotRootDir e) {
                                logger.error("session directory {} not root for image file {}", root, uri, e);
                            }
                        }
                        // ignore instanceNumber, numFrames, as they don't really apply to secondary files
                    }
                    secondary.addEntries_entry(entry);
                }
                final XnatResourcecatalogBean resource = new XnatResourcecatalogBean();
                resource.setLabel(RESOURCE_LABEL_SECONDARY);
                resource.setFormat(RESOURCE_FORMAT);
                resource.setContent(RESOURCE_CONTENT_SECONDARY);
                catalogFileMap.put(secondaryCatalogLocation, new AbstractMap.SimpleEntry<>(resource, secondary));
            }

        } catch (IOException e) {
            log.log("Unable to save file for scan " + id, e);
        }

        return catalogFileMap;
    }

    private File fixLocation(File file, @Nullable File catalogLocation, boolean isPrimaryImagingSOP) {
        if (catalogLocation != null) {
            // We've already determined the location, just move files
            return moveFile(file, catalogLocation.toPath());
        }

        if (!root.getAbsolutePath().matches(XNAT_GENERATED_SCAN_PATH_REGEX)) {
            // This isn't an XNAT-generated path, let's not modify it
            return root;
        }

        Path location = root.toPath();

        // Set subdir to scanID
        int count = location.getNameCount();
        int scanDirIdx = count - 2;
        Path scanDir = location.getName(scanDirIdx);
        if (!scanDir.toString().equals(id)) {
            location = location.getRoot().resolve(location.subpath(0, scanDirIdx))
                    .resolve(id).resolve(location.subpath(scanDirIdx+1, count));
        }

        // Set resource dir to secondary
        if (!isPrimaryImagingSOP && !location.endsWith(RESOURCE_LABEL_SECONDARY)) {
            location = location.getParent().resolve(RESOURCE_LABEL_SECONDARY);
        }

        return moveFile(file, location);
    }

    private File moveFile(File file, Path destination) {
        // If the destination hasn't changed, use root
        if (destination.toAbsolutePath().equals(root.toPath())) {
            return root;
        }

        // Move files if we've changed the location
        try {
            if (Files.notExists(destination)) {
                Files.createDirectories(destination);
            }
            Files.move(file.toPath(), destination.resolve(file.getName()));
        } catch (IOException e) {
            logger.error("Unable to move {} to {}", file, destination, e);
            return root;
        }
        return destination.toFile();
    }

    private static final Object MUTEX = new Object();
}
