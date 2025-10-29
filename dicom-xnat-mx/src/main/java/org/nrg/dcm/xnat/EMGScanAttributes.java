/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.EMGScanAttributes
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
 * DICOM to XNAT attribute mappings for EMG scan data.
 * Maps EMG-specific DICOM attributes to XNAT scan properties.
 */
final class EMGScanAttributes {
    private EMGScanAttributes() {}  // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageScanAttributes.get());

    static {
        // EMG-specific scan attributes
        s.add("muscleGroup", Tag.SeriesDescription);
        s.add("recordingDuration", Tag.AcquisitionDuration);
    }
}
