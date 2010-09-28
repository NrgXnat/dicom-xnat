/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Arrays;

import org.dcm4che2.data.Tag;
import org.junit.Test;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.ExtAttrDef.Multiplex;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import com.google.common.collect.ImmutableMap;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class MREchoTimeAttributeTest {
	private static final DicomAttributeIndex TE = new FixedDicomAttributeIndex(Tag.EchoTime);
	private static final DicomAttributeIndex ECHO_NUM = new FixedDicomAttributeIndex(Tag.EchoNumbers);
	
	/**
	 * Test method for {@link org.nrg.dcm.xnat.MREchoTimeAttribute#MREchoTimeAttribute()}.
	 */
	@Test
	public void testMREchoTimeAttribute() {
		final XnatAttrDef tedef = new MREchoTimeAttribute();
		assertEquals(Arrays.asList(TE, ECHO_NUM), tedef.getAttrs());
	}

	/**
	 * Test method for {@link org.nrg.dcm.xnat.MREchoTimeAttribute#convertText(java.util.Map)}.
	 */
	@Test
	public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
		final XnatAttrDef tedef = new MREchoTimeAttribute();
		final String text = tedef.convertText(ImmutableMap.of(TE, "1500.0", ECHO_NUM, "1"));
		assertEquals(text, "1500.0");
	}

	/**
	 * Test method for {@link org.nrg.dcm.xnat.MREchoTimeAttribute#demultiplex(java.util.Map)}.
	 */
	@Test
	public void testDemultiplex() throws Exception {
		final Multiplex<DicomAttributeIndex,String> tedef = new MREchoTimeAttribute();
		final ExtAttrValue dmv = tedef.demultiplex(ImmutableMap.of(TE, "1200.0", ECHO_NUM, "1"));
		assertEquals("parameters/addParam", dmv.getName());
		assertEquals("1200.0", dmv.getText());
		assertEquals(ImmutableMap.of("name", "MultiEcho_TE1"), dmv.getAttrs());
	}

	/**
	 * Test method for {@link org.nrg.dcm.xnat.MREchoTimeAttribute#getIndexAttribute()}.
	 */
	@Test
	public void testGetIndexAttribute() {
		final Multiplex<DicomAttributeIndex,String> tedef = new MREchoTimeAttribute();
		assertEquals(ECHO_NUM, tedef.getIndexAttribute());
	}
}
