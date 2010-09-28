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
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;

import org.dcm4che2.data.Tag;
import org.dcm4che2.data.UID;
import org.nrg.attr.ExtAttrDef;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.ReadableAttrDefSet;
import org.nrg.attr.Utils;
import org.nrg.attr.Utils.NotRootDir;
import org.nrg.dcm.AttrAdapter;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.DicomMetadataStore;
import org.nrg.dcm.FixedDicomAttributeIndex;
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
import org.nrg.xdat.bean.base.BaseElement.FormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class DICOMScanBuilder {
	private final static Map<String,BeanBuilder> imageScanBeanBuilders = Maps.newHashMap();
	private final static Map<Class<? extends XnatImagescandataBean>,Map<String,BeanBuilder>> scanBeanBuilders = Maps.newHashMap();
	private final static Map<String,Class<? extends XnatImagescandataBean>> scanBeanClasses = Maps.newHashMap();
	private final static Map<Class<? extends XnatImagescandataBean>,ReadableAttrDefSet<DicomAttributeIndex,String>> scanTypeAttrs = Maps.newHashMap();

	static {
		scanBeanClasses.put(UID.ComputedRadiographyImageStorage, XnatCrscandataBean.class);
		scanTypeAttrs.put(XnatCrscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatCrscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.CTImageStorage, XnatCtscandataBean.class);
		scanBeanClasses.put(UID.EnhancedCTImageStorage, XnatCtscandataBean.class);
		scanTypeAttrs.put(XnatCtscandataBean.class, CTScanAttributes.get());
		scanBeanBuilders.put(XnatCtscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		scanBeanBuilders.get(XnatCtscandataBean.class).putAll(CTScanAttributes.getBeanBuilders());

		scanBeanClasses.put(UID.XRay3DCraniofacialImageStorage, XnatDx3dcraniofacialscandataBean.class);
		scanTypeAttrs.put(XnatDx3dcraniofacialscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatDx3dcraniofacialscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		// TODO: UID for this SOP?
		scanTypeAttrs.put(XnatDxscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatDxscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID._12leadECGWaveformStorage, XnatEcgscandataBean.class);
		scanBeanClasses.put(UID.AmbulatoryECGWaveformStorage, XnatEcgscandataBean.class);
		scanTypeAttrs.put(XnatEcgscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEcgscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.CardiacElectrophysiologyWaveformStorage, XnatEpsscandataBean.class);
		scanTypeAttrs.put(XnatEpsscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEpsscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		// TODO: SOP Class for visual light endoscopy?
		scanTypeAttrs.put(XnatEsscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEsscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.VideoEndoscopicImageStorage, XnatEsvscandataBean.class);
		scanTypeAttrs.put(XnatEsvscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatEsvscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		// TODO: SOP class for visual light microscopy?
		scanTypeAttrs.put(XnatGmscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatGmscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.VideoMicroscopicImageStorage, XnatGmvscandataBean.class);
		scanTypeAttrs.put(XnatGmvscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatGmvscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.HemodynamicWaveformStorage, XnatHdscandataBean.class);
		scanTypeAttrs.put(XnatHdscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatHdscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.DigitalIntraoralXRayImageStorageForPresentation, XnatIoscandataBean.class);
		scanBeanClasses.put(UID.DigitalIntraoralXRayImageStorageForProcessing, XnatIoscandataBean.class);
		scanTypeAttrs.put(XnatIoscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatIoscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.DigitalMammographyXRayImageStorageForPresentation, XnatMgscandataBean.class);
		scanBeanClasses.put(UID.DigitalMammographyXRayImageStorageForProcessing, XnatMgscandataBean.class);
		scanTypeAttrs.put(XnatMgscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatMgscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.MRImageStorage, XnatMrscandataBean.class);
		scanBeanClasses.put(UID.EnhancedMRImageStorage, XnatMrscandataBean.class);
		scanTypeAttrs.put(XnatMrscandataBean.class, MRScanAttributes.get());
		scanBeanBuilders.put(XnatMrscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.NuclearMedicineImageStorage, XnatNmscandataBean.class);
		scanTypeAttrs.put(XnatNmscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatNmscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.OphthalmicPhotography8BitImageStorage, XnatOpscandataBean.class);
		scanBeanClasses.put(UID.OphthalmicPhotography16BitImageStorage, XnatOpscandataBean.class);
		scanTypeAttrs.put(XnatOpscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatOpscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.OphthalmicTomographyImageStorage, XnatOptscandataBean.class);
		scanTypeAttrs.put(XnatOptscandataBean.class, OPTScanAttributes.get());
		scanBeanBuilders.put(XnatOptscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.PositronEmissionTomographyImageStorage, XnatPetscandataBean.class);
		scanBeanClasses.put(UID.EnhancedPETImageStorage, XnatPetscandataBean.class);
		scanTypeAttrs.put(XnatPetscandataBean.class, PETScanAttributes.get());
		scanBeanBuilders.put(XnatPetscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.XRayRadiofluoroscopicImageStorage, XnatRfscandataBean.class);
		scanTypeAttrs.put(XnatRfscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatRfscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
		
		scanBeanClasses.put(UID.RTImageStorage, XnatRtimagescandataBean.class);
		scanBeanClasses.put(UID.RTDoseStorage, XnatRtimagescandataBean.class);
		scanTypeAttrs.put(XnatRtimagescandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatRtimagescandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.SecondaryCaptureImageStorage, XnatScscandataBean.class);
		scanTypeAttrs.put(XnatScscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatScscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: visible light slide-coordinates microscopy
		scanTypeAttrs.put(XnatSmscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatSmscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.UltrasoundImageStorage, XnatUsscandataBean.class);
		scanBeanClasses.put(UID.UltrasoundMultiframeImageStorage, XnatUsscandataBean.class);
		scanTypeAttrs.put(XnatUsscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatUsscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.XRayAngiographicImageStorage, XnatXascandataBean.class);
		scanTypeAttrs.put(XnatXascandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatXascandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		// TODO: visible light photography
		scanTypeAttrs.put(XnatXcscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatXcscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.VideoPhotographicImageStorage, XnatXcvscandataBean.class);
		scanTypeAttrs.put(XnatXcvscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatXcvscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));

		scanBeanClasses.put(UID.BasicTextSRStorage, XnatOtherdicomscandataBean.class);
		scanBeanClasses.put(UID.EnhancedSRStorage, XnatOtherdicomscandataBean.class);
		scanBeanClasses.put(UID.SiemensCSANonImageStorage, XnatOtherdicomscandataBean.class);
		scanTypeAttrs.put(XnatOtherdicomscandataBean.class, ImageScanAttributes.get());
		scanBeanBuilders.put(XnatOtherdicomscandataBean.class, Maps.newHashMap(imageScanBeanBuilders));
	}

	public static Set<DicomAttributeIndex> getNativeTypeAttrs() {
		final Set<DicomAttributeIndex> attrs = Sets.newLinkedHashSet();
		for (final ReadableAttrDefSet<DicomAttributeIndex,String> attrDefs : scanTypeAttrs.values()) {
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

	private final static class ImageFileComparator implements Comparator<File> {
		private static final String SORTING_ATTR = "instanceNumber";
		private final Map<File,? extends Collection<ExtAttrValue>> values;

		ImageFileComparator(final Map<File,? extends Collection<ExtAttrValue>> values) {
			this.values = values;
		}

		private String getAttributeValue(final File f, final String attr) {
			if (null == values || null == values.get(f)) { return null; }
			for (final ExtAttrValue eav : values.get(f)) {
				if (attr.equals(eav.getName())) {
					return eav.getText();
				}
			}
			return null;
		}

		public int compare(final File f1, final File f2) {
			Integer i1, i2;
			try {
				i1 = Integer.valueOf(getAttributeValue(f1, SORTING_ATTR));
			} catch (NumberFormatException e) {
				i1 = null;
			}
			try {
				i2 = Integer.valueOf(getAttributeValue(f2, SORTING_ATTR));
			} catch (NumberFormatException e) {
				i2 = null;
			}

			if (null == i1) {
				return null == i2 ? f1.compareTo(f2) : -1;
			} else if (null == i2) {
				return 1;
			}
			if (i1.equals(i2)) {
				return f1.compareTo(f2);    // might be distinct files; compare pathnames lexicographically
			} else {
				return i1.compareTo(i2);
			}
		}

	}

	private static <K,C> C getInstance(final K key,
			final Map<String,Class<? extends C>> classes) {
		final Class<? extends C> clazz = classes.get(key);
		if (null == clazz) {
			return null;
		} else {
			try {
				return clazz.newInstance();
			} catch (InstantiationException e) {
				throw new RuntimeException(e);
			} catch (IllegalAccessException e) {
				throw new RuntimeException(e);
			}
		}
	}


	static XnatImagescandataBean createScanBean(final String leadSOPClass) {
		final XnatImagescandataBean scan = getInstance(leadSOPClass, scanBeanClasses);
		return null == scan ? new XnatOtherdicomscandataBean() : scan;
	}

	@SuppressWarnings("unchecked")
	public XnatImagescandataBean build(final String id, final Series series)
	throws IOException,SQLException {
		final String scanSOPClass = DICOMSessionBuilder.getLeadSOPClass(series.getSOPClasses());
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
		final Map<File,List<ExtAttrValue>> unsorted = fileAttrs.getValuesForFiles();
		final SortedMap<File,List<ExtAttrValue>> sorted = Maps.newTreeMap(new ImageFileComparator(unsorted));
		sorted.putAll(fileAttrs.getValuesForFiles());
		final SortedMap<File,List<ExtAttrValue>> fileValues = Collections.unmodifiableSortedMap(sorted);

		if (fileValues.isEmpty()) {
			throw new FileNotFoundException("scan " + id + " contains no image files");
		}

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
			for (final Map.Entry<File,List<ExtAttrValue>> me : fileValues.entrySet()) {
				final File file = me.getKey();
				final List<ExtAttrValue> values = me.getValue();
				final ExtAttrValue sopAttr = values.remove(0);
				assert ImageFileAttributes.SOPClassUID.equals(sopAttr.getName());
				final String fileSOPClass = sopAttr.getText();
				if (null == scanSOPClass || !scanSOPClass.equals(fileSOPClass)) {
					secondaryFiles.add(file);
					continue;
				}
				int frames = 1;		// one frame per file unless otherwise specified
				final CatDcmentryBean entry = new CatDcmentryBean();
				for (final ExtAttrValue val : org.nrg.session.SessionBuilder.setValues(entry, me.getValue(),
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
