/**
 * Copyright (c) 2006,2009-2010 Washington University
 */
package org.nrg.dcm.xnat;

import org.dcm4che2.data.Tag;

import org.nrg.dcm.AttrDefs;
import org.nrg.dcm.MutableAttrDefs;

/**
 * Attributes for a dcmEntry (DICOM file entry for catalog)
 * @author Kevin A. Archie <karchie@wustl.edu>
 */
public class ImageFileAttributes {
	private ImageFileAttributes() {}    // no instantiation
	static public AttrDefs get() { return s; }

	public static final String SOPClassUID = "SOP_Class_UID";

	static final private MutableAttrDefs s = new MutableAttrDefs();
	static {
		s.add(SOPClassUID, Tag.SOPClassUID);    // required by SessionBuilder
		s.add("URI");
		s.add("UID", Tag.SOPInstanceUID);
		s.add("instanceNumber", Tag.InstanceNumber);
		s.add(new XnatAttrDef.OptionalWrapper(new XnatAttrDef.Int("numFrames", Tag.NumberOfFrames)));	// used for scan dimensions
	}
}
