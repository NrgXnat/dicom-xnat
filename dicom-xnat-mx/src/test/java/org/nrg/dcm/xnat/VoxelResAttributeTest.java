package org.nrg.dcm.xnat;

import static org.junit.Assert.*;

import java.util.Arrays;

import org.dcm4che2.data.Tag;
import org.junit.Test;
import org.nrg.attr.ExtAttrValue;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import com.google.common.collect.ImmutableMap;

public class VoxelResAttributeTest {
	private static final DicomAttributeIndex PIXEL_SPACING = new FixedDicomAttributeIndex(Tag.PixelSpacing);
	private static final DicomAttributeIndex SLICE_THICKNESS = new FixedDicomAttributeIndex(Tag.SliceThickness);

	@Test
	public void testVoxelResAttribute() {
		final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
		assertEquals(Arrays.asList(PIXEL_SPACING, SLICE_THICKNESS), voxelResDef.getAttrs());
	}

	@Test
	public void testConvertMapOfDicomAttributeIndexString() throws Exception {
		final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
		final ExtAttrValue voxelRes = voxelResDef.convert(ImmutableMap.of(PIXEL_SPACING, "1\\1.5", SLICE_THICKNESS, "2"));
		assertNull(voxelRes.getText());
		assertEquals(ImmutableMap.of("x", "1.0", "y", "1.5", "z", "2.0"), voxelRes.getAttrs());
	}

	@Test
	public void testConvertTextMapOfDicomAttributeIndexString() throws Exception {
		final XnatAttrDef voxelResDef = new VoxelResAttribute("voxelRes");
		final String text = voxelResDef.convertText(ImmutableMap.of(PIXEL_SPACING, "1\\1.5", SLICE_THICKNESS, "2"));
		assertNull(text);
	}
}
