/*
 * Copyright (c) 2012 Washington University
 */
package org.nrg.dcm.xnat;

import org.nrg.dcm.DicomMetadataStore;
import org.nrg.xdat.bean.XnatImagesessiondataBean;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public interface XnatImagesessiondataBeanFactory {
    /**
     * Attempt to create a XnatImagesessiondataBean, given the provided metadata.
     * @param store DicomMetadataStore containing the study metadata
     * @param studyInstanceUID study to be translated to a session
     * @return a XnatImagesessiondataBean (subclass) instance, of type determined by
     *  the study metadata; or null if this factory does not create sessions matching
     *  the provided study.
     */
    XnatImagesessiondataBean create(DicomMetadataStore store, String studyInstanceUID);
}