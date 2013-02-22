/**
 * Copyright (c) 2012 Washington University
 */
package org.nrg.dcm.xnat;

import static org.nrg.dcm.Attributes.SOPClassUID;

import java.util.Set;

import org.dcm4che2.data.UID;
import org.nrg.dcm.SOPModel;
import org.nrg.xdat.bean.XnatCrsessiondataBean;
import org.nrg.xdat.bean.XnatCtsessiondataBean;
import org.nrg.xdat.bean.XnatDxsessiondataBean;
import org.nrg.xdat.bean.XnatImagesessiondataBean;
import org.nrg.xdat.bean.XnatMgsessiondataBean;
import org.nrg.xdat.bean.XnatMrsessiondataBean;
import org.nrg.xdat.bean.XnatNmsessiondataBean;
import org.nrg.xdat.bean.XnatOptsessiondataBean;
import org.nrg.xdat.bean.XnatPetsessiondataBean;
import org.nrg.xdat.bean.XnatRtsessiondataBean;
import org.nrg.xdat.bean.XnatSrsessiondataBean;
import org.nrg.xdat.bean.XnatUssessiondataBean;
import org.nrg.xdat.bean.XnatXasessiondataBean;
import org.slf4j.Logger;

import com.google.common.base.Function;
import com.google.common.collect.ImmutableMap;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public final class SOPMapXnatImagesessiondataBeanFactory extends
        AttributeMapXnatImagesessiondataBeanFactory {
    private final static ImmutableMap<String,Class<? extends XnatImagesessiondataBean>>
    SOP_CLASSES = ImmutableMap.<String,Class<? extends XnatImagesessiondataBean>>builder()
            .put(UID.MRImageStorage, XnatMrsessiondataBean.class)
            .put(UID.EnhancedMRImageStorage, XnatMrsessiondataBean.class)
            .put(UID.PositronEmissionTomographyImageStorage, XnatPetsessiondataBean.class)
            .put(UID.EnhancedPETImageStorage, XnatPetsessiondataBean.class)
            .put(UID.CTImageStorage, XnatCtsessiondataBean.class)
            .put(UID.EnhancedCTImageStorage, XnatCtsessiondataBean.class)
            .put(UID.XRayAngiographicImageStorage, XnatXasessiondataBean.class)
            .put(UID.UltrasoundImageStorage, XnatUssessiondataBean.class)
            .put(UID.UltrasoundMultiframeImageStorage, XnatUssessiondataBean.class)
            .put(UID.RTImageStorage, XnatRtsessiondataBean.class)
            .put(UID.RTDoseStorage, XnatRtsessiondataBean.class)
            .put(UID.ComputedRadiographyImageStorage, XnatCrsessiondataBean.class)
            .put(UID.OphthalmicTomographyImageStorage, XnatOptsessiondataBean.class)
            .put(UID.DigitalMammographyXRayImageStorageForPresentation, XnatMgsessiondataBean.class)
            .put(UID.DigitalMammographyXRayImageStorageForProcessing, XnatMgsessiondataBean.class)
            .put(UID.DigitalXRayImageStorageForPresentation, XnatDxsessiondataBean.class)
            .put(UID.DigitalXRayImageStorageForProcessing, XnatDxsessiondataBean.class)
            .put(UID.NuclearMedicineImageStorage, XnatNmsessiondataBean.class)
            .put(UID.BasicTextSRStorage, XnatSrsessiondataBean.class)
            .put(UID.EnhancedSRStorage, XnatSrsessiondataBean.class)
            .build();

    private final static Function<Set<String>,String> LEAD_SOP_EXTRACTOR = new Function<Set<String>,String>() {
        public String apply(final Set<String> sops) {
            return SOPModel.getLeadSOPClass(sops);
        }
    };
    
    /**
     * @param attribute DICOM attribute
     * @param logger
     */
    public SOPMapXnatImagesessiondataBeanFactory(final Logger logger) {
        super(SOPClassUID, SOP_CLASSES, LEAD_SOP_EXTRACTOR, logger);
    }
}
