/*
 * dicom-xnat-util: org.nrg.dcm.TextExtractorTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm;

import org.dcm4che3.data.Tag;
import org.dcm4che3.data.VR;
import org.junit.Test;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public class TextExtractorTest {

    /**
     * Test method for {@link org.nrg.dcm.TextExtractor#extract(org.dcm4che2.data.DicomObject)}.
     */
    @Test
    public void testExtract() {
        final TextExtractor extractor = new TextExtractor(Tag.StudyComments);
        final DicomObjectI o = DicomObjectFactory.newInstance();
        assertNull(extractor.extract(o));
        o.putString(Tag.StudyComments, VR.LO.toString(), "test");
        assertEquals("test", extractor.extract(o));
    }
}
