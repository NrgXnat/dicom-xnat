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
        // lensType uses CodeMeaning to store macro/standard/telephoto/wide/other
        s.add("lensType", Tag.CodeMeaning);
        // focalLength uses ConvolutionKernel to store focal length value
        s.add("focalLength", Tag.ConvolutionKernel);

        // Lighting conditions
        // lightSource uses CodingSchemeDesignator to store natural/LED/halogen/fluorescent/flash/polarized/other
        s.add("lightSource", Tag.CodingSchemeDesignator);
        // colorTemperature uses CodeValue
        s.add("colorTemperature", Tag.CodeValue);

        // Photography purpose and documentation
        // imagingPurpose uses CodingSchemeVersion for purpose classification
        s.add("imagingPurpose", Tag.CodingSchemeVersion);
        s.add("bodyPart", Tag.BodyPartExamined);
        s.add("clinicalIndication", Tag.StudyComments);
        s.add("observations", Tag.StudyComments);
        // standardizationLevel uses SeriesComments to store standardization info
        s.add("standardizationLevel", Tag.SeriesDescription);
    }
}
