package org.nrg.dcm.id;

import org.nrg.dcm.Extractor;
import org.nrg.dcm.xnat.AbstractConditionalAttrDef;

import java.io.IOException;
import java.io.Reader;
import java.util.List;

/**
 * Provides extractors and validation rules for DICOM object identification.
 * <p>
 * This interface defines methods for providing, parsing, and validating extractors
 * used to derive identifiers (project, subject, session) from DICOM objects.
 * Implementations supply extractors based on configuration sources such as files,
 * databases, or hardcoded rules.
 *
 */
public interface ExtractorProvider {
    /**
     * Provides extractors for the specified type.
     *
     * @param type the extractor type (PROJECT, SUBJECT, or SESSION)
     * @return a list of extractors for the specified type
     */
    List<Extractor> provide(CompositeDicomObjectIdentifier.ExtractorType type);

    /**
     * Provides validation rules for the specified extractor type.
     *
     * @param type the extractor type (PROJECT, SUBJECT, or SESSION)
     * @return a list of rules for validating identifiers
     */
    List<AbstractConditionalAttrDef.Rule> provideRules(CompositeDicomObjectIdentifier.ExtractorType type);

    /**
     * Parses a configuration source as extractors.
     *
     * @param source a reader providing extractor configuration
     * @return a list of extractors parsed from the source
     * @throws IOException if an error occurs reading the source
     */
    List<Extractor> parseAsExtractors(Reader source) throws IOException;

    /**
     * Parses a configuration source as validation rules.
     *
     * @param source a reader providing rule configuration
     * @return a list of rules parsed from the source
     * @throws IOException if an error occurs reading the source
     */
    List<AbstractConditionalAttrDef.Rule> parseAsRules(Reader source) throws IOException;

    /**
     * Validates extractors for the specified type.
     *
     * @param type the extractor type to validate
     * @return a list of validation error messages, empty if valid
     */
    List<String> validate(CompositeDicomObjectIdentifier.ExtractorType type);

    /**
     * Validates all extractors.
     *
     * @return a list of validation error messages, empty if all valid
     */
    List<String> validate();

}
