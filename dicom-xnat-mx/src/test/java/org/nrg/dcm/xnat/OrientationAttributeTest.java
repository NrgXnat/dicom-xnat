/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

import org.dcm4che2.data.Tag;
import org.junit.Test;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class OrientationAttributeTest {
	static final DicomAttributeIndex IMAGE_ORIENT_PATIENT = new FixedDicomAttributeIndex(Tag.ImageOrientationPatient);

	/**
	 * Test method for {@link org.nrg.dcm.xnat.OrientationAttribute#OrientationAttribute(java.lang.String)}.
	 */
	@Test
	public void testOrientationAttribute() {
		final XnatAttrDef orientDef = new OrientationAttribute("orientation");
		assertEquals(Arrays.asList(IMAGE_ORIENT_PATIENT), orientDef.getAttrs());
	}

	/**
	 * Test method for {@link org.nrg.dcm.xnat.OrientationAttribute#convertText(java.util.Map)}.
	 */
	@Test
	public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
		final XnatAttrDef orientDef = new OrientationAttribute("orientation");
		assertEquals("Sag", orientDef.convertText(Collections.singletonMap(IMAGE_ORIENT_PATIENT, "0\\1\\0\\0\\0\\1")));
		assertEquals("Cor", orientDef.convertText(Collections.singletonMap(IMAGE_ORIENT_PATIENT, "0\\0\\1\\1\\0\\0")));
		assertEquals("Tra", orientDef.convertText(Collections.singletonMap(IMAGE_ORIENT_PATIENT, "1\\0\\0\\0\\1\\0")));
	}

}
