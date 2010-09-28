/**
 * Copyright (c) 2009,2010 Washington University
 */
package org.nrg.dcm.xnat;

import org.dcm4che2.data.Tag;
import org.nrg.attr.ReadableAttrDefSet;
import org.nrg.dcm.AttrDefSet;
import org.nrg.dcm.DicomAttributeIndex;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
final class PETScanAttributes {
  private PETScanAttributes() {}  // no instantation
  
  static public ReadableAttrDefSet<DicomAttributeIndex,String> get() { return s; }

  static final private AttrDefSet s = new AttrDefSet(ImageScanAttributes.get());
  
  static {
    s.add(new XnatAttrDef.Time("parameters/scanTime", Tag.SeriesTime));
    s.add("parameters/facility", Tag.InstitutionName);
  }
}
