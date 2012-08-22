/**
 * Copyright (c) 2010-2012 Washington University
 */
package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

import org.junit.Test;
import org.nrg.attr.AbstractExtAttrDef;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.dcm.DicomAttributeIndex;

import static org.nrg.dcm.DicomAttributes.*;

import com.google.common.collect.ImmutableMap;

/**
 * 
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class VoxelResAttributeTest {
    private ExtAttrValue getValue(final XnatAttrDef def, Map<DicomAttributeIndex,String> m) throws ExtAttrException {
        final Iterable<ExtAttrValue> vs = AbstractExtAttrDef.foldl(def, Collections.singletonList(m));
        final Iterator<ExtAttrValue> vsi = vs.iterator();
        assertTrue(vsi.hasNext());
        final ExtAttrValue v = vsi.next();
        assertFalse(vsi.hasNext());
        return v;
    }

    @Test
    public void testConvertMapOfDicomAttributeIndexString() throws Exception {
        final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
        final ExtAttrValue voxelRes = getValue(voxelResDef, ImmutableMap.of(PIXEL_SPACING, "1\\1.5", SLICE_THICKNESS, "2"));
        assertNull(voxelRes.getText());
        assertEquals(ImmutableMap.of("x", "1.0", "y", "1.5", "z", "2.0"), voxelRes.getAttrs());
    }

    @Test
    public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
        final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
        final String text = getValue(voxelResDef, ImmutableMap.of(PIXEL_SPACING, "1\\1.5", SLICE_THICKNESS, "2")).getText();
        assertNull(text);
    }
}
