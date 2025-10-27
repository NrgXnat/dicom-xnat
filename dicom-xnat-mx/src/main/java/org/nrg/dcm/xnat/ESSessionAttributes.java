/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ESSessionAttributes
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
 * DICOM to XNAT attribute mappings for ES (Real-time Video Endoscopy) session data.
 * Maps endoscopy procedure-level DICOM attributes to XNAT session properties.
 *
 * @author XNAT Development Team
 */
final class ESSessionAttributes {
    private ESSessionAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // Endoscope device information
        // CodeValue stores the endoscope type (gastroscope, colonoscope, etc.)
        s.add("endoscopeType", Tag.CodeValue);
        s.add("endoscopeManufacturer", Tag.Manufacturer);
        s.add("endoscopeModel", Tag.ManufacturerModelName);

        // Video recording information
        // SeriesDescription should contain recording format (NTSC, PAL, HD, FullHD, 4K, other)
        s.add("recordingFormat", Tag.SeriesDescription);
        // ConvolutionKernel is repurposed to store frameRate (numeric value)
        s.add("frameRate", Tag.ConvolutionKernel);

        // Clinical procedure information
        // RequestedProcedureDescription stores the procedure name
        s.add("procedureName", Tag.RequestedProcedureDescription);
        s.add("clinicalIndication", Tag.StudyComments);
        // ImageComments stores sedationType
        s.add("sedationType", Tag.ImageComments);

        // Endoscopy findings
        s.add("findings", Tag.StudyComments);
        s.add("diagnosis", Tag.StudyComments);
        s.add("therapeuticInterventions", Tag.StudyComments);
        s.add("recommendedFollowUp", Tag.StudyComments);
    }
}
