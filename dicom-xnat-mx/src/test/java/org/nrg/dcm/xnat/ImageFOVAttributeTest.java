/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Arrays;

import org.dcm4che2.data.Tag;
import org.junit.Test;
import org.nrg.attr.ExtAttrValue;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import com.google.common.collect.ImmutableMap;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class ImageFOVAttributeTest {
	private static final DicomAttributeIndex ROWS = new FixedDicomAttributeIndex(Tag.Rows);
	private static final DicomAttributeIndex COLS = new FixedDicomAttributeIndex(Tag.Columns);
	
	/**
	 * Test method for {@link org.nrg.dcm.xnat.ImageFOVAttribute#ImageFOVAttribute(java.lang.String)}.
	 */
	@Test
	public void testImageFOVAttribute() {
		final XnatAttrDef imageFOV = new ImageFOVAttribute("fov");
		assertEquals(Arrays.asList(ROWS, COLS), imageFOV.getAttrs());
	}

	/**
	 * Test method for {@link org.nrg.dcm.xnat.ImageFOVAttribute#convert(java.util.Map)}.
	 */
	@Test
	public void testConvertMapOfDicomAttributeIndexString() throws Exception {
		final XnatAttrDef fovDef = new ImageFOVAttribute("fov");

		final ExtAttrValue fov = fovDef.convert(ImmutableMap.of(ROWS, "64", COLS, "80"));
		assertEquals(ImmutableMap.of("x", "80", "y", "64"), fov.getAttrs());
		assertNull(fov.getText());
	}

	/**
	 * Test method for {@link org.nrg.dcm.xnat.ImageFOVAttribute#convertText(java.util.Map)}.
	 */
	@Test
	public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
		final XnatAttrDef fovDef = new ImageFOVAttribute("fov");
		final String text = fovDef.convertText(ImmutableMap.of(ROWS, "64", COLS, "80"));
		assertNull(text);
	}

}
