/**
 * Copyright (c) 2012 Washington University
 */
package org.nrg.dcm.xnat;

import static org.nrg.dcm.Attributes.Modality;

import java.util.Set;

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
public class ModalityMapXnatImagesessiondataBeanFactory extends AttributeMapXnatImagesessiondataBeanFactory {
    private final static ImmutableMap<String,Class<? extends XnatImagesessiondataBean>>
    MODALITY_CLASSES = ImmutableMap.<String,Class<? extends XnatImagesessiondataBean>>builder()
    .put("MR", XnatMrsessiondataBean.class)
    .put("PT", XnatPetsessiondataBean.class)
    .put("CT", XnatCtsessiondataBean.class)
    .put("XA", XnatXasessiondataBean.class)
    .put("US", XnatUssessiondataBean.class)
    .put("RT", XnatRtsessiondataBean.class)
    .put("CR", XnatCrsessiondataBean.class)
    .put("OPT", XnatOptsessiondataBean.class)
    .put("MG", XnatMgsessiondataBean.class)
    .put("DX", XnatDxsessiondataBean.class)
    .put("NM", XnatNmsessiondataBean.class)
    .put("SR", XnatSrsessiondataBean.class)
    .build();

    private final static Function<Set<String>,String> LEAD_MODALITY = new Function<Set<String>,String>() {
        public String apply(final Set<String> modalities) {
            return SOPModel.getLeadModality(modalities);
        }
    };

    /**
     * @param attribute
     * @param m
     * @param leadExtractor
     * @param logger
     */
    public ModalityMapXnatImagesessiondataBeanFactory(final Logger logger) {
        super(Modality, MODALITY_CLASSES, LEAD_MODALITY, logger);
    }
}
