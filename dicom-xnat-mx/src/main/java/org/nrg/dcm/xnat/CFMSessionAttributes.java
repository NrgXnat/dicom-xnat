/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.CFMSessionAttributes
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
 * DICOM to XNAT attribute mappings for CFM (Confocal Microscopy) session data.
 * Maps confocal microscopy procedure-level DICOM attributes to XNAT session properties.
 *
 * @author XNAT Development Team
 */
final class CFMSessionAttributes {
    private CFMSessionAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // Microscope device information
        s.add("microscopeManufacturer", Tag.Manufacturer);
        s.add("microscopeModel", Tag.ManufacturerModelName);

        // Optical settings
        s.add("objectiveLens", Tag.CodeValue);
        s.add("laserLine", Tag.SeriesDescription);
        s.add("laserPower", Tag.ExposureTime);
        s.add("pinholeDiameter", Tag.ReferencedImageSequence);

        // Scanning mode
        s.add("scanMode", Tag.ScanningSequence);

        // Sample preparation
        s.add("samplePreparation", Tag.RequestedProcedureDescription);
        s.add("acquisitionDate", Tag.SeriesDate);

        // Clinical information
        s.add("clinicalIndication", Tag.StudyComments);
        s.add("observations", Tag.StudyComments);
    }
}
