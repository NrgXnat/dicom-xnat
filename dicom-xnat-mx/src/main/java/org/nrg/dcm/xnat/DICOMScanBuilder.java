/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.dcm.xnat;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.dcm4che2.data.Tag;
import org.nrg.attr.ExtAttrDef;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.Utils;
import org.nrg.attr.Utils.NotRootDir;
import org.nrg.dcm.AttrAdapter;
import org.nrg.dcm.AttrDefs;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.DicomMetadataStore;
import org.nrg.dcm.FixedDicomAttributeIndex;
import org.nrg.dcm.SOPModel;
import org.nrg.io.RelativePathWriter;
import org.nrg.io.RelativePathWriterFactory;
import org.nrg.session.BeanBuilder;
import org.nrg.ulog.MicroLog;
import org.nrg.xdat.bean.CatDcmcatalogBean;
import org.nrg.xdat.bean.CatDcmentryBean;
import org.nrg.xdat.bean.XnatAddfieldBean;
import org.nrg.xdat.bean.XnatCrscandataBean;
import org.nrg.xdat.bean.XnatCtscandataBean;
import org.nrg.xdat.bean.XnatDx3dcraniofacialscandataBean;
import org.nrg.xdat.bean.XnatDxscandataBean;
import org.nrg.xdat.bean.XnatEcgscandataBean;
import org.nrg.xdat.bean.XnatEpsscandataBean;
import org.nrg.xdat.bean.XnatEsscandataBean;
import org.nrg.xdat.bean.XnatEsvscandataBean;
import org.nrg.xdat.bean.XnatGmscandataBean;
import org.nrg.xdat.bean.XnatGmvscandataBean;
import org.nrg.xdat.bean.XnatHdscandataBean;
import org.nrg.xdat.bean.XnatImagescandataBean;
import org.nrg.xdat.bean.XnatIoscandataBean;
import org.nrg.xdat.bean.XnatMgscandataBean;
import org.nrg.xdat.bean.XnatMrscandataBean;
import org.nrg.xdat.bean.XnatNmscandataBean;
import org.nrg.xdat.bean.XnatOpscandataBean;
import org.nrg.xdat.bean.XnatOptscandataBean;
import org.nrg.xdat.bean.XnatOtherdicomscandataBean;
import org.nrg.xdat.bean.XnatPetscandataBean;
import org.nrg.xdat.bean.XnatResourcecatalogBean;
import org.nrg.xdat.bean.XnatRfscandataBean;
import org.nrg.xdat.bean.XnatRtimagescandataBean;
import org.nrg.xdat.bean.XnatScscandataBean;
import org.nrg.xdat.bean.XnatSmscandataBean;
import org.nrg.xdat.bean.XnatUsscandataBean;
import org.nrg.xdat.bean.XnatXascandataBean;
import org.nrg.xdat.bean.XnatXcscandataBean;
import org.nrg.xdat.bean.XnatXcvscandataBean;
import org.nrg.xdat.bean.base.BaseElement;
import org.nrg.xdat.bean.base.BaseElement.FormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Supplier;
import com.google.common.collect.ListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.google.common.collect.Sets;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class DICOMScanBuilder {
	private final static Map<String,BeanBuilder> imageScanBeanBuilders = Maps.newHashMap();
	private final static Map<Class<? extends XnatImagescandataBean>,Map<String,BeanBuilder>> scanBeanBuilders = Maps.newHashMap();
	private final static Map<Class<? extends XnatImagescandataBean>,AttrDefs> scanTypeAttrs = Maps.newHashMap();

	static {
		scanTypeAttrs.put(XnatCrscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatCrscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatCtscandataBean.class, CTScanAttributes.get());
		scanBeanBuilders.put(XnatCtscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		scanBeanBuilders.get(XnatCtscandataBean.class).putAll(CTScanAttributes.getBeanBuilders());

		scanTypeAttrs.put(XnatDx3dcraniofacialscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatDx3dcraniofacialscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: UID for this SOP?
		scanTypeAttrs.put(XnatDxscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatDxscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatEcgscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEcgscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatEpsscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEpsscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: SOP Class for visual light endoscopy?
		scanTypeAttrs.put(XnatEsscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEsscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatEsvscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEsvscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: SOP class for visual light microscopy?
		scanTypeAttrs.put(XnatGmscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatGmscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatGmvscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatGmvscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatHdscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatHdscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatIoscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatIoscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatMgscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatMgscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatMrscandataBean.class, MRScanAttributes.get());
		scanBeanBuilders.put(XnatMrscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatNmscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatNmscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatOpscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatOpscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatOptscandataBean.class, OPTScanAttributes.get());
		scanBeanBuilders.put(XnatOptscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatPetscandataBean.class, PETScanAttributes.get());
		scanBeanBuilders.put(XnatPetscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatRfscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatRfscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatRtimagescandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatRtimagescandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatScscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatScscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: visible light slide-coordinates microscopy
		scanTypeAttrs.put(XnatSmscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatSmscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatUsscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatUsscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatXascandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatXascandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: visible light photography
		scanTypeAttrs.put(XnatXcscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatXcscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatXcvscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatXcvscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanTypeAttrs.put(XnatOtherdicomscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatOtherdicomscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
	}


	public static Set<DicomAttributeIndex> getNativeTypeAttrs() {
		final Set<DicomAttributeIndex> attrs = Sets.newLinkedHashSet();
		for (final AttrDefs attrDefs : scanTypeAttrs.values()) {
			attrs.addAll(attrDefs.getNativeAttrs());
		}
		return Collections.unmodifiableSet(attrs);
	}

	private final static DicomAttributeIndex SERIES_INSTANCE_UID = new FixedDicomAttributeIndex(Tag.SeriesInstanceUID);

	private final Logger logger = LoggerFactory.getLogger(DICOMScanBuilder.class);
	private final DicomMetadataStore store;
	private final File prearcDir;
	private final MicroLog sessionLog;
	private final RelativePathWriterFactory catalogWriterFactory;


	public DICOMScanBuilder(final DicomMetadataStore store,
			final File prearcDir,
			final RelativePathWriterFactory catalogWriterFactory,
			final MicroLog log) {
		this.store = store;
		this.prearcDir = prearcDir;
		this.catalogWriterFactory = catalogWriterFactory;
		this.sessionLog = log;
	}

	private static XnatImagescandataBean createScanBean(final String scanType) {
		try {
			final Class<? extends BaseElement> clazz = XnatClassMapping.getBeanClass(scanType);
			final BaseElement bean = clazz.newInstance();
			assert bean instanceof XnatImagescandataBean;
			return (XnatImagescandataBean) bean;
		} catch (InstantiationException e) {
			throw new RuntimeException(e);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			return new XnatOtherdicomscandataBean();
		}
	}

	@SuppressWarnings("unchecked")
	public XnatImagescandataBean build(final String id, final Series series)
	throws IOException,SQLException {
		final String scanSOPClass = SOPModel.getScanType(series.getSOPClasses());
		final XnatImagescandataBean scan = createScanBean(scanSOPClass);
		final AttrAdapter scanAttrs = new AttrAdapter(store, scanTypeAttrs.get(scan.getClass()));

		final Map<DicomAttributeIndex,String> scanSpec = Collections.singletonMap(SERIES_INSTANCE_UID, series.getUID());

		final Map<ExtAttrDef<DicomAttributeIndex,String>,Exception> scanFailures = Maps.newHashMap();
		final List<ExtAttrValue> scanValues = org.nrg.session.SessionBuilder.getValues(scanAttrs, scanSpec, scanFailures);
		for (final Map.Entry<ExtAttrDef<DicomAttributeIndex,String>,Exception> me: scanFailures.entrySet()) {
			DICOMSessionBuilder.report("scan " + id, me.getKey(), me.getValue(), sessionLog);
		}

		for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(scan, scanValues, scanBeanBuilders.get(scan.getClass()),
				"ID", "parameters/addParam")) {
			if ("ID".equals(val.getName())) {
				scan.setId(id);
			} else if ("parameters/addParam".equals(val.getName())) {
				final XnatAddfieldBean addField = new XnatAddfieldBean();
				addField.setName(val.getAttrs().get("name"));
				addField.setAddfield(val.getText());
				try {
					// This is nasty.  Is there a better way?
					final Method addFieldMethod = scan.getClass().getMethod("addParameters_addparam", XnatAddfieldBean.class);
					addFieldMethod.invoke(scan, addField);
				} catch (Exception e) {
					final StringBuilder sb = new StringBuilder("scan ");
					sb.append(id).append(" does not include a parameters/addParam field");
					sessionLog.log(id, e);
					logger.error(sb.toString(), e);
				}
			} else {
				logger.error("scan field " + val.getName() + " unexpectedly skipped");
			}
		}

		final AttrAdapter fileAttrs = new AttrAdapter(store, scanSpec);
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

		// Some scan-level attributes get put into the catalog file
		final AttrAdapter catalogAttrs = new AttrAdapter(store, scanSpec);
		catalogAttrs.add(CatalogAttributes.get());
		final Map<ExtAttrDef<DicomAttributeIndex,String>,Exception> catalogFailures = Maps.newHashMap();
		final List<ExtAttrValue> catalogValues = org.nrg.session.SessionBuilder.getValues(catalogAttrs, scanSpec, catalogFailures);
		for (final Map.Entry<ExtAttrDef<DicomAttributeIndex,String>,Exception> me: catalogFailures.entrySet()) {
			DICOMSessionBuilder.report("scan " + id + " catalog", me.getKey(), me.getValue(), sessionLog);
		}

		final CatDcmcatalogBean catalog = new CatDcmcatalogBean();
		for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(catalog, catalogValues, "dimensions")) {
			assert "dimensions".equals(val.getName());
			// "dimensions" is set in both the series and the catalog.
			// It's attributes-only and contains only "x" and "y";
			// "z" must be computed from individual DICOM objects.
			try {
				catalog.setDimensions_x(val.getAttrs().get("x"));
				catalog.setDimensions_y(val.getAttrs().get("y"));
			} catch (final FormatException e) {
				sessionLog.log("scan " + id + " dimensions has invalid value", e);
			}
		}
		catalog.setDimensions_volumes(1);	// no obvious DICOM interpretation

		final File scanDir = DICOMSessionBuilder.getCommonRoot(fileValues.keySet());
		if (null == scanDir) {
			throw new IOException("no common root available for files in scan " + id);
		}
		//		else if (!isContained(scanDir, fsdir)) {
		//			throw new IOException("scan " + scanID + " has common root " + scanDir
		//					+ " not under session directory " + fsdir);
		//		}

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
				if (null == scanSOPClass || !scanSOPClass.equals(fileSOPClass)) {
					secondaryFiles.add(file);
					continue;
				}
				int frames = 1;		// one frame per file unless otherwise specified
				final CatDcmentryBean entry = new CatDcmentryBean();
				for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(entry, values,
						ImageFileAttributes.SOPClassUID, "URI", "numFrames")) {
					if (ImageFileAttributes.SOPClassUID.equals(val.getName())) {
						// ignore; we're done with this attribute
					} else if ("URI".equals(val.getName())) {
						try {
							entry.setUri(Utils.getRelativeURI(scanDir, file));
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
			scan.setFrames(numFrames);
			if (numFrames > 0) {
				catalog.setDimensions_z(numFrames);

				final RelativePathWriter writer = catalogWriterFactory.getWriter(scanDir, id);
				try {
					catalog.toXML(writer, true);

					// Make sure the file write succeeds before adding the file element to the scan record.
					final XnatResourcecatalogBean resourceCatalog = new XnatResourcecatalogBean();
					// If this is in the prearc, then set a relative URI (to be completed in the transfer process).
					// Otherwise, set the full path.
					resourceCatalog.setUri(null == prearcDir ? writer.getFullPath() : writer.getRelativePath());
					resourceCatalog.setLabel("DICOM");
					resourceCatalog.setFormat("DICOM");
					resourceCatalog.setContent("RAW");
					scan.addFile(resourceCatalog);
				} finally {
					writer.close();
				}
			}

			// We might have some secondary files (i.e., those with different SOP class)
			// in the series as well
			if (!secondaryFiles.isEmpty()) {
				final CatDcmcatalogBean addCatalog = new CatDcmcatalogBean();
				for (final File f : secondaryFiles) {
					final CatDcmentryBean entry = new CatDcmentryBean();
					for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(entry, fileValues.get(f), "URI", "instanceNumber", "numFrames")) {
						if ("URI".equals(val.getName())) {
							try {
								entry.setUri(Utils.getRelativeURI(scanDir, f));
							} catch (NotRootDir e) {
								logger.error("session directory not root for image file " + f, e);
							}
						}
						// ignore instanceNumber, numFrames, as they don't really apply to secondary files
					}
					addCatalog.addEntries_entry(entry);
				}
				final RelativePathWriter addwriter = catalogWriterFactory.getWriter(scanDir, id + "_secondary");
				try {
					addCatalog.toXML(addwriter, true);

					final XnatResourcecatalogBean addCatalogBean = new XnatResourcecatalogBean();
					addCatalogBean.setUri(null == prearcDir ? addwriter.getFullPath() : addwriter.getRelativePath());
					addCatalogBean.setLabel("secondary");
					addCatalogBean.setFormat("DICOM");
					addCatalogBean.setContent("secondary");
					scan.addFile(addCatalogBean);
				} finally {
					addwriter.close();
				}
			}
		} catch (IOException e) {
			sessionLog.log("Unable to save catalog file for scan " + id, e);
		}

		return scan;
	}
}
