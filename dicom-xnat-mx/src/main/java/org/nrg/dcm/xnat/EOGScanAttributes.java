/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.EOGScanAttributes
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import org.dcm4che2.data.Tag;
import org.nrg.dcm.AttrDefs;
import org.nrg.dcm.MutableAttrDefs;

/**
 * DICOM to XNAT attribute mappings for EOG scan data.
 * Maps EOG-specific DICOM attributes to XNAT scan properties.
 */
final class EOGScanAttributes {
    private EOGScanAttributes() {}  // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageScanAttributes.get());

    static {
        // EOG-specific scan attributes
        s.add("testType", Tag.SeriesDescription);
    }
}
