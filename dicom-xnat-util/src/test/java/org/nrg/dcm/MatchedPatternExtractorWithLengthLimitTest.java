/*
 * dicom-xnat-util: org.nrg.dcm.MatchedPatternExtractorTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm;

import org.dcm4che2.data.Tag;
import org.dcm4che2.data.VR;
import org.junit.Test;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public class MatchedPatternExtractorWithLengthLimitTest {

    /**
     * Test method for {@link MatchedPatternExtractor#extract(DicomObjectI)}.
     */
    @Test
    public void testExtract() {
        final Extractor extractor = new MatchedPatternExtractorWithLengthLimit(Tag.PatientComments,
                Pattern.compile(".*"), 0, 5);
        final DicomObjectI o = DicomObjectFactory.newInstance();
        assertNull(extractor.extract(o));
        o.putString( Tag.PatientComments, VR.LO.toString(), "123456789");
        assertEquals("12345", extractor.extract(o));
        o.putString( Tag.PatientComments, VR.LO.toString(), "12345");
        assertEquals("12345", extractor.extract(o));
        o.putString( Tag.PatientComments, VR.LO.toString(), "123");
        assertEquals("123", extractor.extract(o));
        o.putString(Tag.PatientComments, VR.LO.toString(), "");
        assertNull( extractor.extract(o));
    }
}
