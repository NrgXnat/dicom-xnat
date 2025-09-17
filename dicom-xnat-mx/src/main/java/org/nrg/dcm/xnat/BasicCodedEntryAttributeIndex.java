/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.BasicCodedEntryAttributeIndex
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import org.dcm4che3.data.Tag;
import org.nrg.dcm.AbstractDicomAttributeIndex;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.MultipleDicomElement;
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Describes an attribute derived from a Code Sequence as described in PS 3.3 Section 8
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public final class BasicCodedEntryAttributeIndex extends AbstractDicomAttributeIndex implements DicomAttributeIndex {
	private static final int DEFAULT_VALUE_TAG = Tag.CodeMeaning;

	private final Integer[] sequencePath;
	private final String codingSchemeDesignator;
	private final String codingSchemeVersion;
	private final String columnName;
	private final int valueTag;

	private String attributeName = null;

	public BasicCodedEntryAttributeIndex(final Integer[] sequencePath,
			final String codingSchemeDesignator, final String codingSchemeVersion,
			final String columnName, final int valueTag) {
		this.sequencePath = new Integer[sequencePath.length];
		System.arraycopy(sequencePath, 0, this.sequencePath, 0, sequencePath.length);
		this.codingSchemeDesignator = codingSchemeDesignator;
		this.codingSchemeVersion = codingSchemeVersion;
		this.columnName = columnName;
		this.valueTag = valueTag;
	}

	public BasicCodedEntryAttributeIndex(
			final Integer[] sequencePath,
			final String codingSchemeDesignator,
			final String codingSchemeVersion,
			final String columnName) {
		this(sequencePath, codingSchemeDesignator, codingSchemeVersion, columnName, DEFAULT_VALUE_TAG);
	}

	public BasicCodedEntryAttributeIndex(final Integer[] sequencePath,
			final String codingSchemeDesignator, final String codingSchemeVersion) {
		this(sequencePath, codingSchemeDesignator, codingSchemeVersion,
				buildColumnName(sequencePath, codingSchemeDesignator, codingSchemeVersion),
				DEFAULT_VALUE_TAG);
	}

	private static String buildColumnName(final Integer[] sequencePath,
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
	public String getAttributeName(final DicomObjectI unused) {
		if (null == attributeName) {
			final StringBuilder sb = new StringBuilder();
			sb.append(getAttributeName(unused, sequencePath[sequencePath.length - 1]));
			sb.append("[").append(codingSchemeDesignator);
			sb.append(":v").append(codingSchemeVersion).append("]");
			attributeName = sb.toString();
		}
		return attributeName;
	}

	public String getColumnName() {
		return columnName;
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getElement(org.dcm4che2.data.DicomObject)
	 */
	public DicomElementI getElement(final DicomObjectI doi) {
	    final Set<DicomElementI> sqs = AbstractDicomAttributeIndex.getElements(doi, sequencePath, 0, new LinkedHashSet<>());
	    if (sqs.isEmpty()) {
	        return null;
	    }
	    final Set<DicomElementI> ves = Sets.newLinkedHashSet();
	    for (final DicomElementI sq : sqs) {
	        for (int i = 0, n = sq.countItems(); i < n; i++) {
	            final DicomObjectI elem = sq.getDicomObject(i);
	            if (codingSchemeDesignator.equals(elem.getString(Tag.CodingSchemeDesignator)) &&
	                    codingSchemeVersion.equals(elem.getString(Tag.CodingSchemeVersion))) {
	                final DicomElementI ve = elem.get(valueTag);
	                if (null != ve) {
	                    ves.add(ve);
	                }
	                break;
	            }
	        }
		}
	    final Iterator<DicomElementI> vesi = ves.iterator();
	    if (!vesi.hasNext()) {
	        return null;
	    }
	    final DicomElementI ve0 = vesi.next();
	    if (vesi.hasNext()) {
	        return new MultipleDicomElement(doi, ve0, Iterators.toArray(vesi, DicomElementI.class));
	    } else {
	        return ve0;
	    }
	}

	/* (non-Javadoc)
	 * @see org.nrg.dcm.DicomAttributeIndex#getPath(org.dcm4che2.data.DicomObject)
	 */
	public Integer[] getPath(final DicomObjectI unused) {
		return Arrays.copyOf(sequencePath, sequencePath.length);
	}
}
