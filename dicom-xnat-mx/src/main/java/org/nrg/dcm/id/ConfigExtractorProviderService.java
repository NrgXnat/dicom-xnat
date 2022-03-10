package org.nrg.dcm.id;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.nrg.config.entities.Configuration;
import org.nrg.config.services.ConfigService;
import org.nrg.dcm.Extractor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
public class ConfigExtractorProviderService implements ExtractorProviderService {
    private final ConfigService _configService;
    private final RoutingRuleParser _routingRuleParser;

    public static final String DICOM_ROUTING_TOOL = "dicom";
    public static final String PROJECT_ROUTING_CONFIG = "projectRules";
    public static final String SUBJECT_ROUTING_CONFIG = "subjectRules";
    public static final String SESSION_ROUTING_CONFIG = "sessionRules";
    public static final String AA_ROUTING_CONFIG = "aaRules";

    public ConfigExtractorProviderService( ConfigService configService, RoutingRuleParser routingRuleParser) {
        _configService = configService;
        _routingRuleParser = routingRuleParser;
    }

    @Override
    public List<Extractor> provide( CompositeDicomObjectIdentifier.ExtractorType type) {
        List<Extractor> extractors = new ArrayList<>();
        String config = null;
        switch (type) {
            case PROJECT:
                config = PROJECT_ROUTING_CONFIG;
                break;
            case SUBJECT:
                config = SUBJECT_ROUTING_CONFIG;
                break;
            case SESSION:
                config = SESSION_ROUTING_CONFIG;
                break;
            case AA:
                config = AA_ROUTING_CONFIG;
                break;
        }
        final Configuration configuration = _configService.getConfig(DICOM_ROUTING_TOOL, config);
        if (configuration == null || !configuration.isEnabled() ||
                !configuration.getStatus().equals(Configuration.ENABLED_STRING) ||
                StringUtils.isBlank(configuration.getContents())) {
            return extractors;
        }
        Extractor extractor = _routingRuleParser.parseDicomRuleToExtractor( configuration.getContents());
        if( extractor == null) {
            String msg = String.format("Failed to parse %s expression to an Extractor: '%s'", type, configuration.getContents());
            log.error( msg);
            throw new IllegalArgumentException( msg);
        }
        return Collections.singletonList( extractor);
    }
}
