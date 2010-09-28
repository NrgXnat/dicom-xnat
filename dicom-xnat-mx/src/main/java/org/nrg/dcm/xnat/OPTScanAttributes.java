/*
 * Copyright (c) 2006-2010 Washington University
 */
package org.nrg.dcm.xnat;

import org.dcm4che2.data.Tag;

import org.nrg.dcm.AttrDefSet;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.attr.ReadableAttrDefSet;

/**
 * optScanData attributes
 * @author Kevin A. Archie <karchie@wustl.edu>
 */
class OPTScanAttributes {
	private OPTScanAttributes() {} // no instantiation

	static public ReadableAttrDefSet<DicomAttributeIndex,String> get() { return s; }

	static final private AttrDefSet s = new AttrDefSet(ImageScanAttributes.get());

	static {
		// type: in performed protocol code sequence
		s.add(new VoxelResAttribute("parameters/voxelRes"));
		s.add(new ImageFOVAttribute("parameters/fov"));
		s.add("laterality", Tag.Laterality);
		s.add("parameters/illumination_wavelength", Tag.IlluminationWaveLength);
		s.add("parameters/illumination_power", Tag.IlluminationPower);
		s.add(new XnatAttrDef.Time("parameters/scanTime", Tag.SeriesTime));
		s.add("parameters/imageType", Tag.ImageType);
	}
}
