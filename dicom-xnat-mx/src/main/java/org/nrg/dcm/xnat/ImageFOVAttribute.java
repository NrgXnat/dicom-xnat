/**
 * Copyright (c) 2009-2011 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import org.nrg.attr.BasicExtAttrValue;
import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;

import static org.nrg.dcm.Attributes.*;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

/**
 * 
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
final class ImageFOVAttribute extends XnatAttrDef.Abstract<Map<?,Integer>> {
    ImageFOVAttribute(final String name) {
        super(name, Rows, Cols);
    }

    enum Fields { ROWS, COLS };

    public Map<?,Integer> start() { return Maps.newEnumMap(Fields.class); }

    @SuppressWarnings("unchecked")
    public Map<?,Integer> foldl(final Map<?,Integer> a, final Map<? extends DicomAttributeIndex,? extends String> m)
            throws ExtAttrException {
        final int x, y;
        try {
            y = Integer.parseInt(m.get(Rows));
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(Rows, m.get(Rows),
                    getName(), "not valid integer value");
        }
        try {
            x = Integer.parseInt(m.get(Cols));
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(Cols, m.get(Cols),
                    getName(), "not valid integer value");
        }
        final Map<Fields,Integer> v = ImmutableMap.of(Fields.ROWS, y, Fields.COLS, x);
        if (a.isEmpty() || a.equals(v)) {
            return v;
        } else {
            throw new NoUniqueValueException(getName(), Arrays.asList(a, v));
        }
    }

    public Iterable<ExtAttrValue> apply(final Map<?,Integer> a) {
        return Collections.<ExtAttrValue>singletonList(new BasicExtAttrValue(getName(), null,
                ImmutableMap.of("x", Integer.toString(a.get(Fields.COLS)),
                        "y", Integer.toString(a.get(Fields.ROWS)))));   
    }
}