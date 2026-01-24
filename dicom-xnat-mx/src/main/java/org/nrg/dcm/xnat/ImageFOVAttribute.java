/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ImageFOVAttribute
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import static org.nrg.dcm.NamedAttributes.Cols;
import static org.nrg.dcm.NamedAttributes.Rows;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.nrg.attr.BasicExtAttrValue;
import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;

/**
 *
 *
 */
final class ImageFOVAttribute extends XnatAttrDef.Abstract<Map<ImageFOVAttribute.Fields,Integer>> {
    enum Fields { ROWS, COLS };

    ImageFOVAttribute(final String name) {
        super(name, Rows, Cols);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<Fields,Integer> identity() { return new EnumMap<>(Fields.class); }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<Fields,Integer> accumulate(final Map<Fields,Integer> a, final Map<? extends DicomAttributeIndex,? extends String> m)
            throws ExtAttrException {
        final String rows = m.get(Rows), columns = m.get(Cols);
        if (null == rows || null == columns) {
            return a;
        }
        final int x, y;
        try {
            y = Integer.parseInt(rows);
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(this, Rows, rows, getName(), "not valid integer value");
        }
        try {
            x = Integer.parseInt(columns);
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(this, Cols, columns, getName(), "not valid integer value");
        }
        return combine(a, Map.of(Fields.ROWS, y, Fields.COLS, x));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<Fields,Integer> combine(final Map<Fields,Integer> a1, final Map<Fields,Integer> a2) throws NoUniqueValueException {
        if (a1 == null || a1.isEmpty() || a1.equals(a2)) {
            return a2;
        } else if (a2 == null || a2.isEmpty()) {
            return a1;
        } else {
            throw new NoUniqueValueException(this, List.of(a1, a2));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final Map<Fields,Integer> a) throws NoUniqueValueException {
        if (a.containsKey(Fields.COLS) && a.containsKey(Fields.ROWS)) {
            return Stream.of(new BasicExtAttrValue(getName(), null,
                    Map.of("x", Integer.toString(a.get(Fields.COLS)),
                            "y", Integer.toString(a.get(Fields.ROWS)))));
        } else {
            throw new NoUniqueValueException(this, a.entrySet());
        }
    }
}
