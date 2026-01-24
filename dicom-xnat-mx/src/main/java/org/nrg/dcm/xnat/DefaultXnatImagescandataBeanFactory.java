/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ModalityMapXnatImagesessiondataBeanFactory
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import org.nrg.dcm.DicomMetadataStore;
import org.nrg.dcm.SOPModel;
import org.nrg.xdat.bean.XnatImagescandataBean;
import org.nrg.xdat.bean.XnatOtherdicomscandataBean;

/**
 * Default factory for creating XNAT imaging scan beans from DICOM series data.
 * <p>
 * This factory uses the SOP class UIDs from a series to determine the appropriate
 * scan bean type. If the SOP classes map to a known scan type, the corresponding
 * bean is created. If no specific scan type is found, an XnatOtherdicomscandataBean
 * is returned as a fallback.
 * </p>
 */
public class DefaultXnatImagescandataBeanFactory extends XnatImagescandataBeanFactory {
    /**
     * {@inheritDoc}
     */
    @Override
    public XnatImagescandataBean create(Series series, DicomMetadataStore store) {
        final String scanSOPClass = SOPModel.getScanType(series.getSOPClasses());
        try {
            return XnatClassMapping.forBaseClass(XnatImagescandataBean.class).create(scanSOPClass);
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            return new XnatOtherdicomscandataBean();
        }
    }
}
