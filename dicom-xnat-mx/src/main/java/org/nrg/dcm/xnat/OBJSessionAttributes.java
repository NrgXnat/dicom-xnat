/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.OBJSessionAttributes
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
 * DICOM to XNAT attribute mappings for OBJ (Encapsulated Object Storage) session data.
 * Maps 3D model-level DICOM attributes to XNAT session properties.
 *
 * @author XNAT Development Team
 */
final class OBJSessionAttributes {
    private OBJSessionAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // Model format and encoding information
        s.add("modelFormat", Tag.Modality);
        s.add("mimeType", Tag.SeriesDescription);

        // Model description and metadata
        s.add("modelDescription", Tag.StudyDescription);
        s.add("studyComments", Tag.StudyComments);

        // File information
        s.add("fileName", Tag.RequestedProcedureDescription);
        s.add("fileSize", Tag.ImageComments);
    }
}
