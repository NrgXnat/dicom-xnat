/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.PASessionAttributes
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
 * DICOM to XNAT attribute mappings for PA (Photoacoustic Imaging) session data.
 * Maps photoacoustic imaging procedure-level DICOM attributes to XNAT session properties.
 *
 * @author XNAT Development Team
 */
final class PASessionAttributes {
    private PASessionAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageSessionAttributes.get());

    static {
        // System information
        s.add("systemManufacturer", Tag.Manufacturer);
        s.add("systemModel", Tag.ManufacturerModelName);

        // Laser parameters
        s.add("laserWavelength", Tag.SeriesDescription);
        s.add("laserPulseWidth", Tag.ExposureTime);
        s.add("laserRepetitionRate", Tag.FrameTime);

        // Transducer information
        s.add("transducerType", Tag.CodeValue);
        s.add("transducerFrequency", Tag.SamplesPerPixel);

        // Acquisition settings
        s.add("acquisitionMode", Tag.ScanningSequence);
        s.add("samplingRate", Tag.BitsAllocated);
        s.add("imagingDepth", Tag.FrameIncrementPointer);

        // Coupling medium
        s.add("coupling", Tag.RequestedProcedureDescription);

        // Target and clinical information
        s.add("targetArea", Tag.CodeValue);
        s.add("clinicalIndication", Tag.StudyComments);
        s.add("findings", Tag.StudyComments);
    }
}
