/*
 * dicom-xnat-util: org.nrg.xnat.DicomObjectIdentifier
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.xnat;

import java.util.SortedSet;

import org.dcm4che2.data.DicomObject;

/**
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public abstract class DicomObjectIdentifier<ProjectT> {
    protected String identityTypeLabel = this.getClass().getSimpleName();

    /**
     * Determines to which project a specified DICOM object belongs
     * @param o DicomObject
     * @return project object
     */
    public abstract ProjectT getProject(DicomObject o);
    
    public abstract String getSessionLabel(DicomObject o);
    
    public abstract String getSubjectLabel(DicomObject o);

    /**
     * What DICOM attributes does this identifier use?
     * @return sorted set of DICOM attribute tags
     */
    public abstract SortedSet<Integer> getTags();
    
    /**
     * Does this object request autoarchiving?
     * @param o DicomObject
     * @return true if object requests autoarchiving
     * @return false if object requests no autoarchiving
     * @return null if object does not specify autoarchiving
     */
    public abstract Boolean requestsAutoarchive(DicomObject o);

    /**
     * Identifier types have labels for UI components. The default name is derived from the class name.
     *
     * @return label of this type of identifier, class name by default.
     */
    public String getIdentifierTypeLabel() {
        return identityTypeLabel;
    }

    public void setIdentifierTypeLabel( String label) { identityTypeLabel = label;}

}
