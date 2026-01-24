/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.MapperConditionalAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;


public class MapperConditionalAttrDef extends AbstractConditionalAttrDef<String> {
    private final Function<String,String> mapper;

    /**
     * @param name attribute name
     * @param mapper function defining value conversion
     * @param rules
     */
    public MapperConditionalAttrDef(final String name,
            final Function<String,String> mapper,
            final Rule... rules) {
        super(name, rules);
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final String a) throws ExtAttrException {
        return applyString(a);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String accumulate(final String a, final Map<? extends DicomAttributeIndex,? extends String> m)
            throws ExtAttrException {
        String v = null;
        for (final Rule rule : this) {
            final String val = rule.getValue(m);
            if (null != val) {
                final String match = mapper.apply(val);
                if (null != match) {
                    v = match;
                    break;
                }
            }
        }
        if (null == v) {
            return a;
        } else if (a == null || a.equals(v)) {
            return v;
        } else {
            throw new NoUniqueValueException(this, List.of(a, v));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String combine(final String a1, final String a2) throws NoUniqueValueException {
        return combineUnique(a1, a2);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String identity() { return null; }
}
