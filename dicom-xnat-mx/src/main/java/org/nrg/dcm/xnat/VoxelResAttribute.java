/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.VoxelResAttribute
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import static org.nrg.dcm.DicomAttributes.PIXEL_SPACING;
import static org.nrg.dcm.DicomAttributes.SLICE_THICKNESS;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.nrg.attr.BasicExtAttrValue;
import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;


final class VoxelResAttribute extends XnatAttrDef.Abstract<Map<String,Double>> {
    VoxelResAttribute(final String name) {
        super(name, PIXEL_SPACING, SLICE_THICKNESS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String,Double> identity() { return new LinkedHashMap<>(); }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public Map<String,Double> accumulate(final Map<String,Double> a,
            final Map<? extends DicomAttributeIndex,? extends String> m)
                    throws ExtAttrException {
        final String vrxy = m.get(PIXEL_SPACING), sliceThickness = m.get(SLICE_THICKNESS);
        if (null == vrxy || null == sliceThickness) {
            return a;
        }

        final String[] xy = vrxy.split("\\\\");
        if (2 != xy.length) {
            throw new ConversionFailureException(this, PIXEL_SPACING, vrxy,
                    "Expect two values separated by delimiter \\");
        }
        final double x, y, z;
        try {
            x = Double.parseDouble(xy[0]);
            y = Double.parseDouble(xy[1]);
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(this, PIXEL_SPACING, vrxy,
                    getName(), "cannot be translated to real numbers");
        }
        try {
            z = Double.parseDouble(m.get(SLICE_THICKNESS));
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(this, SLICE_THICKNESS,
                    m.get(SLICE_THICKNESS), getName(),
                    "cannot be translated to a real number");
        }
        return combine(a, Map.of("x", x, "y", y, "z", z));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String,Double> combine(final Map<String,Double> a1, final Map<String,Double> a2) throws NoUniqueValueException {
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
    public Stream<ExtAttrValue> apply(final Map<String,Double> a) throws NoUniqueValueException {
        if (a.containsKey("x") && a.containsKey("y") && a.containsKey("z")) {
            return Stream.of(new BasicExtAttrValue(getName(), null,
                    Map.of("x", String.valueOf(a.get("x")),
                            "y", String.valueOf(a.get("y")),
                            "z", String.valueOf(a.get("z")))));
        } else {
            throw new NoUniqueValueException(this, a.entrySet());
        }
    }
}
