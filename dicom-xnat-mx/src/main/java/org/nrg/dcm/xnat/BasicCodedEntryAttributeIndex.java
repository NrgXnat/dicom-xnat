/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Arrays;

import org.dcm4che2.data.DicomElement;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.data.Tag;
import org.nrg.dcm.DicomAttributeIndex;

/**
 * Describes an attribute derived from a Code Sequence as described in PS 3.3 Section 8
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public final class BasicCodedEntryAttributeIndex implements DicomAttributeIndex {
	private static final int DEFAULT_VALUE_TAG = Tag.CodeMeaning;

	private final int[] sequencePath;
	private final String codingSchemeDesignator, codingSchemeVersion;
	private final String columnName;
	private final int valueTag;

	private String attributeName = null;

	/**
	 * 
	 */
	public BasicCodedEntryAttributeIndex(final int[] sequencePath,
			final String codingSchemeDesignator, final String codingSchemeVersion,
			final String columnName, final int valueTag) {
		this.sequencePath = new int[sequencePath.length];
		System.arraycopy(sequencePath, 0, this.sequencePath, 0, sequencePath.length);
		this.codingSchemeDesignator = codingSchemeDesignator;
		this.codingSchemeVersion = codingSchemeVersion;
		this.columnName = columnName;
		this.valueTag = valueTag;
	}

	public BasicCodedEntryAttributeIndex(final int[] sequencePath,
			final String codingSchemeDesignator, final String codingSchemeVersion,
			final String columnName) {
		this(sequencePath, codingSchemeDesignator, codingSchemeVersion, columnName, DEFAULT_VALUE_TAG);
	}

	public BasicCodedEntryAttributeIndex(final int[] sequencePath,
			final String codingSchemeDesignator, final String codingSchemeVersion) {
		this(sequencePath, codingSchemeDesignator, codingSchemeVersion,
				buildColumnName(sequencePath, codingSchemeDesignator, codingSchemeVersion),
				DEFAULT_VALUE_TAG);
	}

	private static String buildColumnName(final int[] sequencePath,
			final String designator, final String version) {
		final StringBuilder sb = new StringBuilder("cosq");
		for (final int elem : sequencePath) {
			sb.append(String.format("%08x", elem));
		}
		sb.append("_").append(makeColumnName(designator));
		sb.append("_").append(makeColumnName(version));
		return sb.toString();
	}

	private static String makeColumnName(final String s) {
		return s.replaceAll("[^\\w]", "_");
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getAttributeName(org.dcm4che2.data.DicomObject)
	 */
	public String getAttributeName(final DicomObject unused) {
		if (null == attributeName) {
			final StringBuilder sb = new StringBuilder();
			sb.append(unused.nameOf(sequencePath[sequencePath.length - 1]));
			sb.append("[").append(codingSchemeDesignator);
			sb.append(":v").append(codingSchemeVersion).append("]");
			attributeName = sb.toString();
		}
		return attributeName;
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getColumnName()
	 */
	public String getColumnName() {
		return columnName;
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getElement(org.dcm4che2.data.DicomObject)
	 */
	public DicomElement getElement(final DicomObject o) {
		final DicomElement sq = o.get(sequencePath);
		for (int i = 0, n = sq.countItems(); i < n; i++) {
			final DicomObject elem = sq.getDicomObject(i);
			if (codingSchemeDesignator.equals(elem.getString(Tag.CodingSchemeDesignator)) &&
					codingSchemeVersion.equals(elem.getString(Tag.CodingSchemeVersion))) {
				return elem.get(valueTag);
			}
		}
		return null;
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getPath(org.dcm4che2.data.DicomObject)
	 */
	public int[] getPath(final DicomObject unused) {
		return Arrays.copyOf(sequencePath, sequencePath.length);
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getString(org.dcm4che2.data.DicomObject)
	 */
	public String getString(final DicomObject o) {
		final DicomElement e = getElement(o);
		return null == e ? null : e.getString(o.getSpecificCharacterSet(), o.cacheGet());
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getStrings(org.dcm4che2.data.DicomObject)
	 */
	public String[] getStrings(final DicomObject o) {
		final DicomElement e = getElement(o);
		return null == e ? null : e.getStrings(o.getSpecificCharacterSet(), o.cacheGet());
	}
}
