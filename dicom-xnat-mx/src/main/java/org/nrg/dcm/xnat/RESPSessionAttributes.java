/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.RESPSessionAttributes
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
 * DICOM to XNAT attribute mappings for RESP (Respiratory Waveform) session data.
 * Maps respiratory monitoring procedure-level DICOM attributes to XNAT session properties.
 */
final class RESPSessionAttributes {
    private RESPSessionAttributes() {}  // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // Sensor information
        s.add("sensorType", Tag.CodeValue);

        // Clinical information
        s.add("respiratoryIndication", Tag.StudyComments);
    }
}
