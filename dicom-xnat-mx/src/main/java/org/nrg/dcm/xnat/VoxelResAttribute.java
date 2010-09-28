/**
 * Copyright (c) 2007,2010 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Map;

import org.dcm4che2.data.Tag;

import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.BasicExtAttrValue;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import com.google.common.collect.ImmutableMap;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
final class VoxelResAttribute extends XnatAttrDef.Abstract {
	private static final DicomAttributeIndex PIXEL_SPACING = new FixedDicomAttributeIndex(Tag.PixelSpacing);
	private static final DicomAttributeIndex SLICE_THICKNESS = new FixedDicomAttributeIndex(Tag.SliceThickness);

	VoxelResAttribute(final String name) {
		super(name, PIXEL_SPACING, SLICE_THICKNESS);
	}

	@Override
	public ExtAttrValue convert(final Map<DicomAttributeIndex,String> attrs)
	throws ConversionFailureException {
		final String vrxy = attrs.get(PIXEL_SPACING);
		if (null == vrxy) {
			throw new ConversionFailureException(PIXEL_SPACING, null,
					getName(), "Pixel Spacing attribute undefined");
		}
		int delimiter = vrxy.indexOf('\\');
		if (delimiter < 0) {
			throw new ConversionFailureException(PIXEL_SPACING, vrxy,
			"delimiter \\ is missing");
		}

		final float x, y, z;
		try {
			x = Float.parseFloat(vrxy.substring(0, delimiter));
			y = Float.parseFloat(vrxy.substring(delimiter+1));
		} catch (NumberFormatException e) {
			throw new ConversionFailureException(PIXEL_SPACING, vrxy,
					getName(), "cannot be translated to real numbers");
		}
		final String sliceThickness = attrs.get(SLICE_THICKNESS);
		if (null == sliceThickness) {
			throw new ConversionFailureException(SLICE_THICKNESS, null,
					getName(), "Slice Thickness attribute undefined");
		}
		try {
			z = Float.parseFloat(attrs.get(SLICE_THICKNESS));
		} catch (NumberFormatException e) {
			throw new ConversionFailureException(SLICE_THICKNESS,
					attrs.get(SLICE_THICKNESS), getName(),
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
