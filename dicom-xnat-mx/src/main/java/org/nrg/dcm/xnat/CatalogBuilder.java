/**
 * Copyright 2010 Washington University
 */
package org.nrg.dcm.xnat;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;

import org.nrg.attr.ExtAttrDef;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.Utils;
import org.nrg.attr.Utils.NotRootDir;
import org.nrg.dcm.AttrAdapter;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.DicomMetadataStore;
import org.nrg.io.RelativePathWriter;
import org.nrg.io.RelativePathWriterFactory;
import org.nrg.ulog.MicroLog;
import org.nrg.xdat.bean.CatDcmcatalogBean;
import org.nrg.xdat.bean.CatDcmentryBean;
import org.nrg.xdat.bean.base.BaseElement.FormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.collect.ListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class CatalogBuilder implements Callable<Collection<CatDcmcatalogBean>> {
	private final Logger logger = LoggerFactory.getLogger(CatalogBuilder.class);
	private final String id;
	private final MicroLog log;
	private final DicomMetadataStore store;
	private final File root;
	private final Map<DicomAttributeIndex,String> constraints = Maps.newLinkedHashMap();
	private final RelativePathWriterFactory catalogWriterFactory;
	
	public CatalogBuilder(final String id, final MicroLog log,
			final DicomMetadataStore store, final File root,
			final RelativePathWriterFactory catalogWriterFactory,
			final Map<DicomAttributeIndex,String> constraints) {
		this.id = id;
		this.log = log;
		this.store = store;
		this.root = root;
		this.catalogWriterFactory = catalogWriterFactory;
		this.constraints.putAll(constraints);
	}
	
	/**
	 * 
	 */
	public Collection<CatDcmcatalogBean> call() throws Exception {
		final AttrAdapter fileAttrs = new AttrAdapter(store, constraints);
		fileAttrs.add(ImageFileAttributes.get());
		final Multimap<File,ExtAttrValue> unsorted = fileAttrs.getValuesForFiles();
		if (unsorted.isEmpty()) {
			throw new FileNotFoundException("scan " + id + " contains no image files");			
		}
		final ListMultimap<File,ExtAttrValue> sorted = Multimaps.newListMultimap(
				new TreeMap<File,Collection<ExtAttrValue>>(new ImageFileComparator(unsorted)),
				new Supplier<List<ExtAttrValue>>() {
			public List<ExtAttrValue> get() { return Lists.newArrayList(); }
		});
		sorted.putAll(unsorted);
		final ListMultimap<File,ExtAttrValue> fileValues = Multimaps.unmodifiableListMultimap(sorted);
		assert !fileValues.isEmpty();


		final Collection<CatDcmcatalogBean> catalogs = Lists.newArrayList();
		
		final AttrAdapter catalogAttrs = new AttrAdapter(store, constraints);
		catalogAttrs.add(CatalogAttributes.get());
		final Map<ExtAttrDef<DicomAttributeIndex,String>,Exception> catalogFailures = Maps.newHashMap();
		final List<ExtAttrValue> catalogValues = org.nrg.session.SessionBuilder.getValues(catalogAttrs, constraints, catalogFailures);
		for (final Map.Entry<ExtAttrDef<DicomAttributeIndex,String>,Exception> me: catalogFailures.entrySet()) {
			DICOMSessionBuilder.report(id, me.getKey(), me.getValue(), log);
		}

		final CatDcmcatalogBean catalog = new CatDcmcatalogBean();
		catalogs.add(catalog);
		for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(catalog, catalogValues, "dimensions")) {
			assert "dimensions".equals(val.getName());
			// "dimensions" is set in both the series and the catalog.
			// It's attributes-only and contains only "x" and "y";
			// "z" must be computed from individual DICOM objects.
			try {
				catalog.setDimensions_x(val.getAttrs().get("x"));
				catalog.setDimensions_y(val.getAttrs().get("y"));
			} catch (final FormatException e) {
				log.log(id + " dimensions has invalid value", e);
			}
		}
		catalog.setDimensions_volumes(1);	// no obvious DICOM interpretation

		// Write the catalog file(s) and add entries to the scan record.
		try {
			// Add an entry for each file to the catalog, and count total number of frames (z dimension)
			final Collection<File> secondaryFiles = new ArrayList<File>();
			int numFrames = 0;
			for (final File file : fileValues.keys()) {
				final List<ExtAttrValue> values = fileValues.get(file);
				final ExtAttrValue sopAttr = values.remove(0);
				assert ImageFileAttributes.SOPClassUID.equals(sopAttr.getName());
				final String fileSOPClass = sopAttr.getText();
				// TODO: is this primary imaging, or does it belong in secondary catalog?

				int frames = 1;		// one frame per file unless otherwise specified
				final CatDcmentryBean entry = new CatDcmentryBean();
				for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(entry,values,
						ImageFileAttributes.SOPClassUID, "URI", "numFrames")) {
					if (ImageFileAttributes.SOPClassUID.equals(val.getName())) {
						// ignore; we're done with this attribute
					} else if ("URI".equals(val.getName())) {
						try {
							entry.setUri(Utils.getRelativeURI(root, file));
						} catch (NotRootDir e) {
							logger.error("session directory not root for image file " + file, e);
						}
					} else {
						assert "numFrames".equals(val.getName()) : "unexpected file attribute " + val.getName();
						try {
							frames = Integer.valueOf(val.getText());
						} catch (NumberFormatException e) {
							logger.warn("invalid frame count value " + val.getText() + " in file " + file);
						}
					}
				}
				catalog.addEntries_entry(entry);
				numFrames += frames;
			}
			if (numFrames > 0) {
				catalog.setDimensions_z(numFrames);

				final RelativePathWriter writer = catalogWriterFactory.getWriter(root, id);
				try {
					catalog.toXML(writer, true);
				} finally {
					writer.close();
				}
			}

			// We might have some secondary files (i.e., those with different SOP class)
			// in the series as well
			if (!secondaryFiles.isEmpty()) {
				final CatDcmcatalogBean secondary = new CatDcmcatalogBean();
				catalogs.add(secondary);
				for (final File f : secondaryFiles) {
					final CatDcmentryBean entry = new CatDcmentryBean();
					for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(entry, fileValues.get(f), "URI", "instanceNumber", "numFrames")) {
						if ("URI".equals(val.getName())) {
							try {
								entry.setUri(Utils.getRelativeURI(root, f));
							} catch (NotRootDir e) {
								logger.error("session directory not root for image file " + f, e);
							}
						}
						// ignore instanceNumber, numFrames, as they don't really apply to secondary files
					}
					secondary.addEntries_entry(entry);
				}
				final RelativePathWriter addwriter = catalogWriterFactory.getWriter(root, id + "_secondary");
				try {
					secondary.toXML(addwriter, true);
				} finally {
					addwriter.close();
				}
			}
		} catch (IOException e) {
			log.log("Unable to save file for scan " + id, e);
		}
		
		return catalogs;
	}
}
