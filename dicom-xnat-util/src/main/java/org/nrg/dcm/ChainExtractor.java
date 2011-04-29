/**
 * Copyright (c) 2011 Washington University
 */
package org.nrg.dcm;

import java.util.Arrays;
import java.util.SortedSet;

import org.dcm4che2.data.DicomObject;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableSortedSet;
import com.google.common.collect.Sets;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class ChainExtractor implements Extractor {
    private final Iterable<Extractor> extractors;
    private final SortedSet<Integer> tags;

    public ChainExtractor(final Extractor...extractors) {
        this.extractors = Arrays.asList(extractors);
        final SortedSet<Integer> ts = Sets.newTreeSet();
        for (final Extractor extractor : extractors) {
            ts.addAll(extractor.getTags());
        }
        this.tags = ImmutableSortedSet.copyOf(ts);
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
    
    public SortedSet<Integer> getTags() {
        return tags;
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
