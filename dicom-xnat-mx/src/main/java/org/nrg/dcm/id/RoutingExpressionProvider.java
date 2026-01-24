package org.nrg.dcm.id;

import java.util.List;

/**
 * Provides routing expressions for DICOM anonymization scripts.
 * <p>
 * Routing expressions determine how DICOM data should be anonymized and routed
 * based on attributes within the DICOM object. Implementations supply expressions
 * from various sources such as configuration files, databases, or static definitions.
 * Expressions can be provided for specific extractor types (PROJECT, SUBJECT, SESSION)
 * or for all types.
 *
 */
public interface RoutingExpressionProvider {

    /**
     * Provides routing expressions for the specified extractor type.
     *
     * @param type the extractor type (PROJECT, SUBJECT, or SESSION)
     * @return a list of routing expression strings for the specified type
     */
    List<String> provide(CompositeDicomObjectIdentifier.ExtractorType type);

    /**
     * Provides all configured routing expressions for all types.
     *
     * @return a list of all routing expression strings
     */
    List<String> provide();
}
