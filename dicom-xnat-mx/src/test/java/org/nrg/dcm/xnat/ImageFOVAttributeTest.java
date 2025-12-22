/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ImageFOVAttributeTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.nrg.dcm.NamedAttributes.Cols;
import static org.nrg.dcm.NamedAttributes.Rows;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.Test;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;

public class ImageFOVAttributeTest {	
    /**
     * Test method for {@link org.nrg.dcm.xnat.ImageFOVAttribute#ImageFOVAttribute(java.lang.String)}.
     */
    @Test
    public void testImageFOVAttribute() {
        final ImageFOVAttribute imageFOV = new ImageFOVAttribute("fov");
        assertEquals(Set.of(Cols, Rows), imageFOV.getAttrs());
    }

    /**
     * Test method for {@link org.nrg.dcm.xnat.ImageFOVAttribute#convert(java.util.Map)}.
     */
    @Test
    public void testConvertMapOfDicomAttributeIndexString() throws Exception {
        final ImageFOVAttribute fovDef = new ImageFOVAttribute("fov");
        final List<ExtAttrValue> vs = fovDef.reduce(Stream.of(Map.of(Rows, "64", Cols, "80")))
                .toList();
        assertEquals(1, vs.size());
        final ExtAttrValue fov = vs.getFirst();
        assertEquals(Map.of("x", "80", "y", "64"), fov.getAttrs());
        assertNull(fov.getText());
    }
    
    @Test
    public void testAggregateWithNullValues() throws ExtAttrException {
        final ImageFOVAttribute fovDef = new ImageFOVAttribute("fov");
        final Map<ImageFOVAttribute.Fields,Integer> m0 = fovDef.accumulate(fovDef.identity(), Collections.emptyMap());
        assertTrue(m0.isEmpty());
        final Map<ImageFOVAttribute.Fields,Integer> m1 = fovDef.accumulate(m0, Map.of(Rows, "64", Cols, "96"));
        assertFalse(m1.isEmpty());
        final Map<ImageFOVAttribute.Fields,Integer> m2 = fovDef.accumulate(m1, Collections.emptyMap());
        assertEquals(m1, m2);
        final List<ExtAttrValue> m2b = fovDef.apply(m2).toList();
        assertEquals(1, m2b.size());
        assertEquals(Map.of("x", "96", "y", "64"), m2b.getFirst().getAttrs());
    }
}
