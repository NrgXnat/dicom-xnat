/**
 * Copyright (c) 2011 Washington University
 */
package org.nrg.xnat;

import org.dcm4che2.data.DicomObject;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public interface DicomObjectIdentifier<ProjectT> {
    /**
     * Determines to which project a specified DICOM object belongs
     * @param o DicomObject
     * @return project object
     */
    ProjectT getProject(DicomObject o);
    
    String getSessionLabel(DicomObject o);
    
    String getSubjectLabel(DicomObject o);

    /**
     * Extracts the Study Instance UID from the given DICOM object
     * @param o DicomObject
     * @return Study Instance UID
     */
    String getStudyInstanceUID(DicomObject o);
    
    /**
     * Does this object request autoarchiving?
     * @param o DicomObject
     * @return true if object requests autoarchiving
     * @return false if object requests no autoarchiving
     * @return null if object does not specify autoarchiving
     */
    Boolean requestsAutoarchive(DicomObject o);
}
