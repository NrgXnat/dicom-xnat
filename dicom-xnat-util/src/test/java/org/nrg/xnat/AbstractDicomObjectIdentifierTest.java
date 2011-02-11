/**
 * Copyright (c) 2011 Washington University
 */
package org.nrg.xnat;

import static org.junit.Assert.*;

import java.util.Map;

import org.dcm4che2.data.BasicDicomObject;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.data.Tag;
import org.dcm4che2.data.VR;
import org.junit.Test;

import com.google.common.collect.ImmutableMap;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class AbstractDicomObjectIdentifierTest {
    private final DicomObjectIdentifier<String> ider = new AbstractDicomObjectIdentifier<String>() {
        private final Map<String,String> aliases = ImmutableMap.of(
                "p1", "p1",
                "p01", "p1",
                "p2", "p2");
       
        @Override
        protected String getProject(String alias) {
            return aliases.get(alias);
        }
    };
    
    /**
     * Test method for {@link org.nrg.xnat.AbstractDicomObjectIdentifier#getProject(org.dcm4che2.data.DicomObject)}.
     */
    @Test
    public void testGetProjectDicomObject() {
        final DicomObject o = new BasicDicomObject();
        assertNull(ider.getProject(o));
        o.putString(Tag.AccessionNumber, VR.CS, "foo");
        assertNull(ider.getProject(o));
        o.putString(Tag.AccessionNumber, VR.CS, "p1");
        assertEquals("p1", ider.getProject(o));
        o.putString(Tag.StudyDescription, VR.CS, "bar");
        assertEquals("p1", ider.getProject(o));
        o.putString(Tag.StudyDescription, VR.CS, "p2");
        assertEquals("p2", ider.getProject(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: p01, Subject: subject, Session: session, other stuff");
        assertEquals("p1", ider.getProject(o));
        o.putString(Tag.PatientComments, VR.LO, "PrOjEcT:p2;Subject:test-subject;Session:test-session");
        assertEquals("p2", ider.getProject(o));
    }

    /**
     * Test method for {@link org.nrg.xnat.AbstractDicomObjectIdentifier#getSessionLabel(org.dcm4che2.data.DicomObject)}.
     */
    @Test
    public void testGetSessionLabel() {
        final DicomObject o = new BasicDicomObject();
        o.putString(Tag.PatientID, VR.CS, "sess");
        assertEquals("sess", ider.getSessionLabel(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: foo, Subject: subject, Session: session, other stuff");
        assertEquals("session", ider.getSessionLabel(o));
        o.putString(Tag.PatientComments, VR.LO, "Project:bar;Subject:test-subject;Session:test-session");
        assertEquals("test-session", ider.getSessionLabel(o));
    }

    /**
     * Test method for {@link org.nrg.xnat.AbstractDicomObjectIdentifier#getSubjectLabel(org.dcm4che2.data.DicomObject)}.
     */
    @Test
    public void testGetSubjectLabel() {
        final DicomObject o = new BasicDicomObject();
        o.putString(Tag.PatientName, VR.CS, "subj");
        assertEquals("subj", ider.getSubjectLabel(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: foo, Subject: subject, Session: session, other stuff");
        assertEquals("subject", ider.getSubjectLabel(o));
        o.putString(Tag.PatientComments, VR.LO, "Project:bar;Subject:test-subject;Session:test-session");
        assertEquals("test-subject", ider.getSubjectLabel(o));
    }

    /**
     * Test method for {@link org.nrg.xnat.AbstractDicomObjectIdentifier#getStudyInstanceUID(org.dcm4che2.data.DicomObject)}.
     */
    @Test
    public void testGetStudyInstanceUID() {
        final DicomObject o = new BasicDicomObject();
        o.putString(Tag.StudyInstanceUID, VR.UI, "1.2.3.4");
        assertEquals("1.2.3.4", ider.getStudyInstanceUID(o));
    }

    /**
     * Test method for {@link org.nrg.xnat.AbstractDicomObjectIdentifier#requestsAutoarchive(org.dcm4che2.data.DicomObject)}.
     */
    @Test
    public void testRequestsAutoarchive() {
        final DicomObject o = new BasicDicomObject();
        assertNull(ider.requestsAutoarchive(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: foo, Subject: subject, Session: session, other stuff");
        assertNull(ider.requestsAutoarchive(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: foo, Subject: subject, Session: session, other stuff, aa: false");
        assertFalse(ider.requestsAutoarchive(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: foo, Subject: subject, Session: session, other stuff, aa: boo");
        assertNull(ider.requestsAutoarchive(o));
        o.putString(Tag.StudyComments, VR.LO, "Project: foo, Subject: subject, Session: session, other stuff, aa: True");
        assertTrue(ider.requestsAutoarchive(o));
        o.putString(Tag.PatientComments, VR.LO, "Project:bar;Subject:test-subject;Session:test-session; AA:F,baz");
        assertFalse(ider.requestsAutoarchive(o));
        o.putString(Tag.PatientComments, VR.LO, "Project: bar, Subject: baz, Session: ack, AA: Frank");
        assertNull(ider.requestsAutoarchive(o));
    }
}
