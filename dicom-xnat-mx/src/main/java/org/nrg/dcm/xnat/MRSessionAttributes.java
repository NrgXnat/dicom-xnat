/**
 * Copyright (c) 2006,2010 Washington University
 */
package org.nrg.dcm.xnat;


import org.dcm4che2.data.Tag;

import org.nrg.attr.ReadableAttrDefSet;
import org.nrg.dcm.AttrDefSet;
import org.nrg.dcm.DicomAttributeIndex;


/**
 * mrSessionData attributes
 * @author Kevin A. Archie <karchie@wustl.edu>
 */
final class MRSessionAttributes {
	private MRSessionAttributes() {}    // no instantiation
	static public ReadableAttrDefSet<DicomAttributeIndex,String> get() { return s; }

	static final private AttrDefSet s = new AttrDefSet(ImageSessionAttributes.get());
	static {
		s.add("UID", Tag.StudyInstanceUID);  
		s.add("fieldStrength", Tag.MagneticFieldStrength);
		s.add("dcmAccessionNumber", Tag.AccessionNumber);
		s.add("dcmPatientId", Tag.PatientID);
		s.add("dcmPatientName", Tag.PatientName);
	}
}
