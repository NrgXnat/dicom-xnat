/**
 * Copyright (c) 2009,2010 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Map;

import org.dcm4che2.data.Tag;
import org.nrg.attr.BasicExtAttrValue;
import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import com.google.common.collect.ImmutableMap;

/**
 * 
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
final class ImageFOVAttribute extends XnatAttrDef.Abstract {
	private static final DicomAttributeIndex ROWS = new FixedDicomAttributeIndex(Tag.Rows);
	private static final DicomAttributeIndex COLS = new FixedDicomAttributeIndex(Tag.Columns)
	;
	ImageFOVAttribute(final String name) {
		super(name, ROWS, COLS);
	}

	@Override
	public ExtAttrValue convert(final Map<DicomAttributeIndex,String> attrs)
	throws ConversionFailureException {
		final int x, y;
		try {
			y = Integer.parseInt(attrs.get(ROWS));	// TODO: should be x?
		} catch (NumberFormatException e) {
			throw new ConversionFailureException(ROWS, attrs.get(ROWS),
					getName(), "not valid integer value");
		}
		try {
			x = Integer.parseInt(attrs.get(COLS));	// TODO: should be y?
		} catch (NumberFormatException e) {
			throw new ConversionFailureException(COLS, attrs.get(COLS),
					getName(), "not valid integer value");
		}

		return new BasicExtAttrValue(getName(), null,
				ImmutableMap.of("x", Integer.toString(x), "y", Integer.toString(y)));
	}

	@Override
	public String convertText(Map<DicomAttributeIndex,String> attrs) {
		return null;
	}
}