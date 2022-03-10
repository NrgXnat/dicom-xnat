/*
 * dicom-xnat-util: org.nrg.dcm.MatchedPatternExtractor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.dcm4che2.data.DicomObject;
import org.nrg.dcm.composite.DefaultRoutingLabelsVisitor;
import org.nrg.dcm.composite.RoutingLabelTagsVisitor;
import org.nrg.dcm.composite.RoutingLabelsLexer;
import org.nrg.dcm.composite.RoutingLabelsParser;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.SortedSet;

/**
 * CompositePatternExtractorWithReplacement
 *
 * This class is backwards compatible with MatchedPatternExtractorWithReplacement but expands on it by:
 * 1. Concatenate strings returned by multiple comma-separated expressions.
 * 2. sub expressions can also be a literal string
 * 3. a default value for a sub-expression can be specified in case the tag is missing.
 * 4. a sub-expression's value is "unk" if the tag is missing and a default is not specified.
 */
public class CompositePatternExtractorWithReplacement implements Extractor {
    private RoutingLabelsParser parser;
    private SortedSet<Integer> tags;

    public CompositePatternExtractorWithReplacement(final String patternExpression) throws IOException {
        RoutingLabelsLexer lexer = new RoutingLabelsLexer( CharStreams.fromStream( bytes( patternExpression)));
        parser = new RoutingLabelsParser( new CommonTokenStream(lexer));
        RoutingLabelTagsVisitor tagsVisitor = new RoutingLabelTagsVisitor();
        this.tags = tagsVisitor.getTags( parser.line());
    }

    /*
     * (non-Javadoc)
     * @see org.nrg.dcm.Extractor#extract(org.dcm4che2.data.DicomObject)
     */
    public String extract(final DicomObject o) {
        DefaultRoutingLabelsVisitor visitor = new DefaultRoutingLabelsVisitor( o);
        parser.reset();
        return visitor.visitLine( parser.line());
    }

    @Override
    public SortedSet<Integer> getTags() {
        return tags;
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return "Extracting composite label from tags:" + tags;
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
