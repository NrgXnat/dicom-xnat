/*
 * dicom-xnat-util: org.nrg.dcm.ContainedAssignmentExtractorTest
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

import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public class ContainedAssignmentExtractorTest {

    /**
     * Test method for {@link org.nrg.dcm.ContainedAssignmentExtractor#ContainedAssignmentExtractor(int, java.lang.String, java.lang.String, java.lang.String, int)}.
     */
    @Test
    public void testContainedAssignmentExtractorIntStringStringStringInt() {
        final Extractor extractor = new ContainedAssignmentExtractor(Tag.PatientComments, "foo", "=", Pattern.CASE_INSENSITIVE);
        final DicomObjectI o = DicomObjectFactory.newInstance();
        assertNull(extractor.extract(o));
        o.putString(Tag.PatientComments, VR.LO.toString(), "baz");
        assertNull(extractor.extract(o));
        o.putString(Tag.PatientComments, VR.LO.toString(), "foo=baz");
        assertEquals("baz", extractor.extract(o));
        o.putString(Tag.PatientComments, VR.LO.toString(), "baz=foo;foo=bar;");
        assertEquals("bar", extractor.extract(o));
    }

}
