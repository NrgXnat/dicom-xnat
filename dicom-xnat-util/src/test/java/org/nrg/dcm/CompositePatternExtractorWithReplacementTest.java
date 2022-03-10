/*
 * dicom-xnat-util: org.nrg.dcm.MatchedPatternExtractorTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm;

import org.dcm4che2.data.BasicDicomObject;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.data.Tag;
import org.dcm4che2.data.VR;
import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class CompositePatternExtractorWithReplacementTest {

    /**
     * Test method for {@link CompositePatternExtractorWithReplacement#extract(DicomObject)}.
     */
    @Test
    public void testExtract() {
        try {
            final DicomObject o = new BasicDicomObject();
            o.putString(0x00100010, VR.LO,"snafu");
            o.putString(0x00081030, VR.LO,"XNAT^Project-A");

            String expression = "(0010,0010):([fu]+),\"-\",(0008,1030):XNAT\\^(.*):1 t:- r:_ d:fubar\n";
            Extractor extractor = new CompositePatternExtractorWithReplacement( expression);
            assertEquals("fu-Project_A", extractor.extract( o));

            expression = "(0010,0010):([fu]+),\"-\",(0008,2222):XNAT\\^(.*):1 t:- r:_ d:fubar\n";
            extractor = new CompositePatternExtractorWithReplacement( expression);
            assertEquals("fu-fubar", extractor.extract( o));

            expression = "(0010,0010):([fu]+),\"-\",(0008,2222):XNAT\\^(.*):1 t:- r:_\n";
            extractor = new CompositePatternExtractorWithReplacement( expression);
            assertEquals("fu-unk", extractor.extract( o));

        }
        catch( Exception e) {
            fail( "Unexpected exception: " + e.getMessage());
        }
    }
}
