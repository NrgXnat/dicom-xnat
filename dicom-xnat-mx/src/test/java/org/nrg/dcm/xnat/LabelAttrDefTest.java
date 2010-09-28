/**
 * Copyright (c) 2009,2010 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Collections;

import org.dcm4che2.data.Tag;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import junit.framework.TestCase;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class LabelAttrDefTest extends TestCase {
	private static final DicomAttributeIndex STUDY_DESC = new FixedDicomAttributeIndex(Tag.StudyDescription);
	/**
	 * Test method for {@link org.nrg.dcm.xnat.LabelAttrDef#convertText(java.util.Map)}.
	 */
	public void testConvertTextMapOfIntegerString() throws Exception {
		final XnatAttrDef def = new LabelAttrDef(new XnatAttrDef.Text("test", STUDY_DESC));

		assertEquals("value_with_underscores",
				def.convertText(Collections.singletonMap(STUDY_DESC, "value_with_underscores")));
		assertEquals("value-with-hyphens",
				def.convertText(Collections.singletonMap(STUDY_DESC, "value-with-hyphens")));
		assertEquals("mixed-value_01",
				def.convertText(Collections.singletonMap(STUDY_DESC, "mixed-value_01")));
		assertEquals("____remap____invalid____chars____",
				def.convertText(Collections.singletonMap(STUDY_DESC, "!@#$remap%^&*invalid()+=chars{}[]")));
	}
}
