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
public class MatchedPatternExtractorTest {

    /**
     * Test method for {@link org.nrg.dcm.MatchedPatternExtractor#extract(DicomObjectI)}.
     */
    @Test
    public void testExtract() {
        final Extractor extractor = new MatchedPatternExtractor(Tag.PatientComments,
                Pattern.compile("\\s*(\\w+)\\s*"), 1);
        final DicomObjectI o = DicomObjectFactory.newInstance();
        assertNull(extractor.extract(o));
        o.putString(Tag.PatientComments, VR.LO.toString(), "a b");
        assertNull(extractor.extract(o));
        o.putString(Tag.PatientComments, VR.LO.toString(), " ab");
        assertEquals("ab", extractor.extract(o));
    }
}
