/**
 * Copyright (c) 2007,2010 Washington University
 */
package org.nrg.dcm.xnat;

import org.nrg.attr.ReadableAttrDefSet;
import org.nrg.dcm.AttrDefSet;
import org.nrg.dcm.DicomAttributeIndex;

/**
 * Attributes for a resourceCatalog element,
 * used in mrScanData/file to point to a DICOM file catalog.
 * @author Kevin A. Archie <karchie@wustl.edu>
 */
final class ResourceCatalogAttributes {
	private ResourceCatalogAttributes() {}    // no instantiation
	static public ReadableAttrDefSet<DicomAttributeIndex,String> get() { return s; }

	static final private AttrDefSet s = new AttrDefSet();

	static {
		s.add("URI");	// filled in by 
		s.add("format", "DICOM");
		s.add("content", "RAW");
	}
}
