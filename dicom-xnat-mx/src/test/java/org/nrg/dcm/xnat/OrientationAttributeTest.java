/**
 * Copyright (c) 2010,2011 Washington University
 */
package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

import static org.nrg.dcm.Attributes.*;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class OrientationAttributeTest {
    /**
     * Test method for {@link org.nrg.dcm.xnat.OrientationAttribute#OrientationAttribute(java.lang.String)}.
     */
    @Test
    public void testOrientationAttribute() {
        final XnatAttrDef orientDef = new OrientationAttribute("orientation");
        assertEquals(Arrays.asList(ImageOrientationPatient), orientDef.getAttrs());
    }

    /**
     * Test method for {@link org.nrg.dcm.xnat.OrientationAttribute#convertText(java.util.Map)}.
     */
    @Test
    public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
        final XnatAttrDef orientDef = new OrientationAttribute("orientation");
        assertEquals("Sag", orientDef.convertText(Collections.singletonMap(ImageOrientationPatient, "0\\1\\0\\0\\0\\1")));
        assertEquals("Cor", orientDef.convertText(Collections.singletonMap(ImageOrientationPatient, "0\\0\\1\\1\\0\\0")));
        assertEquals("Tra", orientDef.convertText(Collections.singletonMap(ImageOrientationPatient, "1\\0\\0\\0\\1\\0")));
    }

}
