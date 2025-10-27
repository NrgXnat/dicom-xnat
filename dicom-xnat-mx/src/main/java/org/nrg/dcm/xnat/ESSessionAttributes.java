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
        s.add("endoscopeType", Tag.Modality);
        s.add("endoscopeManufacturer", Tag.Manufacturer);
        s.add("endoscopeModel", Tag.ManufacturerModelName);

        // Video recording information
        s.add("recordingFormat", Tag.SeriesDescription);
        s.add("frameRate", Tag.StudyDescription);

        // Clinical procedure information
        s.add("procedureName", Tag.StudyDescription);
        s.add("clinicalIndication", Tag.StudyComments);
        s.add("sedationType", Tag.StudyComments);

        // Endoscopy findings
        s.add("findings", Tag.StudyComments);
        s.add("diagnosis", Tag.StudyComments);
        s.add("therapeuticInterventions", Tag.StudyComments);
        s.add("recommendedFollowUp", Tag.StudyComments);
    }
}
