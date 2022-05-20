package org.nrg.dcm.id;

import org.nrg.config.services.ConfigService;

/**
 * ExtractorFromConfigProvider
 *
 * is an ExtractorFromRuleProvider that gets expressions from the config service.
 */
public class ExtractorFromConfigProvider extends ExtractorFromRuleProvider {
    public ExtractorFromConfigProvider( ConfigService configService) {
        super( new RoutingExpressionFromConfigProvider( configService));
    }

}
