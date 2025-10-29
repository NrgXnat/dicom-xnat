/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.EOGSessionAttributes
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
 * DICOM to XNAT attribute mappings for EOG (Electrooculography) session data.
 * Maps EOG procedure-level DICOM attributes to XNAT session properties.
 */
final class EOGSessionAttributes {
    private EOGSessionAttributes() {}  // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // Electrode and recording setup
        s.add("electrodeType", Tag.CodeValue);
        s.add("recordingPurpose", Tag.RequestedProcedureDescription);

        // Clinical information
        s.add("clinicalIndication", Tag.StudyComments);
    }
}
