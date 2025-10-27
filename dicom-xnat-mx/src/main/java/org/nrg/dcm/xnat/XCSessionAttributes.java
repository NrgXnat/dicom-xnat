/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.XCSessionAttributes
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
 * DICOM to XNAT attribute mappings for XC (Real-time Video Photography) session data.
 * Maps photography session-level DICOM attributes to XNAT session properties.
 *
 * @author XNAT Development Team
 */
final class XCSessionAttributes {
    private XCSessionAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // Camera device information
        s.add("cameraManufacturer", Tag.Manufacturer);
        s.add("cameraModel", Tag.ManufacturerModelName);

        // Photography parameters
        s.add("lensType", Tag.SeriesDescription);
        s.add("focalLength", Tag.ConvolutionKernel);

        // Lighting conditions
        s.add("lightSource", Tag.SeriesDescription);
        s.add("colorTemperature", Tag.CodeValue);

        // Photography purpose and documentation
        s.add("imagingPurpose", Tag.SeriesDescription);
        s.add("bodyPart", Tag.BodyPartExamined);
        s.add("clinicalIndication", Tag.StudyComments);
        s.add("observations", Tag.StudyComments);
        s.add("standardizationLevel", Tag.StudyDescription);
    }
}
