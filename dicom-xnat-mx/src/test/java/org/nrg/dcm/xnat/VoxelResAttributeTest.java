package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Arrays;

import org.junit.Test;
import org.nrg.attr.ExtAttrValue;

import static org.nrg.dcm.Attributes.*;

import com.google.common.collect.ImmutableMap;

public class VoxelResAttributeTest {
    @Test
    public void testVoxelResAttribute() {
        final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
        assertEquals(Arrays.asList(PixelSpacing, SliceThickness), voxelResDef.getAttrs());
    }

    @Test
    public void testConvertMapOfDicomAttributeIndexString() throws Exception {
        final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
        final ExtAttrValue voxelRes = voxelResDef.convert(ImmutableMap.of(PixelSpacing, "1\\1.5", SliceThickness, "2"));
        assertNull(voxelRes.getText());
        assertEquals(ImmutableMap.of("x", "1.0", "y", "1.5", "z", "2.0"), voxelRes.getAttrs());
    }

    @Test
    public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
        final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
        final String text = voxelResDef.convertText(ImmutableMap.of(PixelSpacing, "1\\1.5", SliceThickness, "2"));
        assertNull(text);
    }
}
