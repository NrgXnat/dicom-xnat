/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.PAScanAttributes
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
 * DICOM to XNAT attribute mappings for PA (Photoacoustic Imaging) scan data.
 * Maps photoacoustic imaging acquisition-level DICOM attributes to XNAT scan properties.
 *
 * @author XNAT Development Team
 */
final class PAScanAttributes {
    private PAScanAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageScanAttributes.get());

    static {
        // Resolution information
        s.add("spatialResolution", Tag.ReferencedBeamNumber);
        s.add("temporalResolution", Tag.FrameTime);

        // Contrast information
        s.add("contrast", Tag.CodeValue);
        s.add("contrastConcentration", Tag.ReferencedImageSequence);

        // Signal quality
        s.add("signalIntensity", Tag.SamplesPerPixel);
        s.add("noiseLevelEstimate", Tag.BitsAllocated);

        // Image quality assessment
        s.add("imageQuality", Tag.ImageComments);
        s.add("artfactPresent", Tag.ImageComments);
        s.add("artifactDescription", Tag.StudyComments);

        // Volumetric data flag
        s.add("volumetricData", Tag.ScanningSequence);

        // Clinical findings
        s.add("clinicalFinding", Tag.StudyComments);
    }
}
