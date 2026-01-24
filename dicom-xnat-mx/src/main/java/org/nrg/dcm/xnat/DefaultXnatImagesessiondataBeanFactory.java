package org.nrg.dcm.xnat;

import static org.nrg.dcm.NamedAttributes.SOPClassUID;
import static org.nrg.dcm.SOPModel.LEAD_SOP_EXTRACTOR;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.nrg.dcm.DicomMetadataStore;
import org.nrg.dcm.SOPModel;
import org.nrg.xdat.bean.XnatImagesessiondataBean;
import org.nrg.xdat.bean.XnatOtherdicomsessiondataBean;

import java.util.Map;
import java.util.Set;

/**
 * Default factory for creating XNAT imaging session beans from DICOM metadata.
 * <p>
 * This factory determines the appropriate session type based on SOP class UIDs found
 * in the DICOM metadata. If no specific session type can be determined but a scan type
 * is identified, it returns a generic "other DICOM" session bean. If neither session
 * nor scan type can be determined, it returns null.
 * </p>
 */
@Slf4j
public class DefaultXnatImagesessiondataBeanFactory extends AttributeMapXnatImagesessiondataBeanFactory {
    /**
     * Constructs a default session bean factory using SOP class UID mapping.
     */
    public DefaultXnatImagesessiondataBeanFactory() {
        // Same as SOPMapXnatImagesessiondataBeanFactory
        super(SOPClassUID, SOPModel.getSessionTypesFromSOPMap(), LEAD_SOP_EXTRACTOR);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Creates a session bean by examining SOP class UIDs in the metadata store.
     * Falls back to a generic session bean if a scan type is identified but no
     * specific session type matches.
     * </p>
     */
    @Override
    public XnatImagesessiondataBean create(final DicomMetadataStore store, final String studyInstanceUID, final Map<String, String> parameters) {
        final Pair<Set<String>, XnatImagesessiondataBean> attributeValuesAndBean = getAttributeValuesAndBean(store, studyInstanceUID);
        if (attributeValuesAndBean.equals(ImmutablePair.<Set<String>, XnatImagesessiondataBean>nullPair())) {
            return null;
        }
        final XnatImagesessiondataBean bean = attributeValuesAndBean.getValue();
        if (bean != null) {
            return bean;
        }
        final Set<String> sopClassUids = attributeValuesAndBean.getKey();
        if (sopClassUids == null || sopClassUids.isEmpty()) {
            return null;
        }
        final String scanBean = SOPModel.getScanType(sopClassUids);
        if (StringUtils.isNotBlank(scanBean)) {
            log.info("Did not find a DICOM session type but did find scan type \"{}\" for SOP class UIDs, returning generic session bean: {}", scanBean, sopClassUids);
            return new XnatOtherdicomsessiondataBean();
        }
        log.info("Did not find a DICOM session or scan type for SOP class UIDs, returning null: {}", sopClassUids);
        return null;
    }
}
