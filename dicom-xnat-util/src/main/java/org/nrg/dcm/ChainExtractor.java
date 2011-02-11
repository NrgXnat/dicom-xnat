/**
 * Copyright (c) 2011 Washington University
 */
package org.nrg.dcm;

import java.util.Arrays;

import org.dcm4che2.data.DicomObject;

import com.google.common.base.Joiner;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class ChainExtractor implements Extractor {
    private final Iterable<Extractor> extractors;

    public ChainExtractor(final Extractor...extractors) {
        this.extractors = Arrays.asList(extractors);
    }

    /* (non-Javadoc)
     * @see org.nrg.dcm.Extractor#extract(org.dcm4che2.data.DicomObject)
     */
    public String extract(final DicomObject o) {
        for (final Extractor extractor : extractors) {
            final String v = extractor.extract(o);
            if (null != v) {
                return v;
            }
        }
        return null;
    }
    
    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder(super.toString());
        sb.append(":");
        Joiner.on(",").appendTo(sb, extractors);
        return sb.toString();
    }
}
