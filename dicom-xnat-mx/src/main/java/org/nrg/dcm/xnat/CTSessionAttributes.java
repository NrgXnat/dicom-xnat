/**
 * Copyright (c) 2008 Washington University
 */
package org.nrg.dcm.xnat;

import org.dcm4che2.data.Tag;
import org.nrg.dcm.AttrDefSet;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.attr.ReadableAttrDefSet;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
final class CTSessionAttributes {
  private CTSessionAttributes() {}    // no instantiation
  static public ReadableAttrDefSet<DicomAttributeIndex,String> get() { return s; }
  
  static final private AttrDefSet s = new AttrDefSet(ImageSessionAttributes.get());
  static {
    s.add("UID", Tag.StudyInstanceUID);  
    s.add("dcmAccessionNumber", Tag.AccessionNumber);
    s.add("dcmPatientId", Tag.PatientID);
    s.add("dcmPatientName", Tag.PatientName);
  }
}
