/**
 * Copyright (c) 2007,2010-2011 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Map;

import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.BasicExtAttrValue;
import org.nrg.dcm.DicomAttributeIndex;

import static org.nrg.dcm.Attributes.*;

import com.google.common.collect.ImmutableMap;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
final class VoxelResAttribute extends XnatAttrDef.Abstract {
    VoxelResAttribute(final String name) {
        super(name, PixelSpacing, SliceThickness);
    }

    @Override
    public ExtAttrValue convert(final Map<DicomAttributeIndex,String> attrs)
    throws ConversionFailureException {
        final String vrxy = attrs.get(PixelSpacing);
        if (null == vrxy) {
            throw new ConversionFailureException(PixelSpacing, null,
                    getName(), "Pixel Spacing attribute undefined");
        }
        int delimiter = vrxy.indexOf('\\');
        if (delimiter < 0) {
            throw new ConversionFailureException(PixelSpacing, vrxy,
            "delimiter \\ is missing");
        }

        final float x, y, z;
        try {
            x = Float.parseFloat(vrxy.substring(0, delimiter));
            y = Float.parseFloat(vrxy.substring(delimiter+1));
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(PixelSpacing, vrxy,
                    getName(), "cannot be translated to real numbers");
        }
        final String sliceThickness = attrs.get(SliceThickness);
        if (null == sliceThickness) {
            throw new ConversionFailureException(SliceThickness, null,
                    getName(), "Slice Thickness attribute undefined");
        }
        try {
            z = Float.parseFloat(attrs.get(SliceThickness));
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(SliceThickness,
                    attrs.get(SliceThickness), getName(),
            "cannot be translated to a real number");
        }
        return new BasicExtAttrValue(getName(), null,
                ImmutableMap.of("x", Float.toString(x), "y", Float.toString(y), "z", Float.toString(z)));
    }

    @Override
    public String convertText(final Map<DicomAttributeIndex,String> attrs) {
        return null;
    }
}
