/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ANNScanAttributes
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
 * DICOM to XNAT attribute mappings for ANN (Microscopy Bulk Simple Annotation) scan data.
 * Maps annotation-level DICOM attributes to XNAT scan properties for microscopy annotations.
 *
 * @author XNAT Development Team
 */
final class ANNScanAttributes {
    private ANNScanAttributes() {}    // no instantiation

    static public AttrDefs get() { return s; }

    static final private MutableAttrDefs s = new MutableAttrDefs(ImageScanAttributes.get());

    static {
        // Annotation metadata
        s.add("annotationType", Tag.CodeValue);
        s.add("annotationTool", Tag.SeriesDescription);
        s.add("annotationVersion", Tag.SoftwareVersions);

        // Annotator information
        s.add("annotator", Tag.ReferencedImageSequence);
        s.add("annotationDateTime", Tag.SeriesDate);

        // Referenced content
        s.add("referencedImageID", Tag.ReferencedImageSequence);

        // Annotation content and status
        s.add("annotationContent", Tag.StudyComments);
        s.add("annotationConfidence", Tag.FrameIncrementPointer);
        s.add("annotationStatus", Tag.ImageComments);
    }
}
