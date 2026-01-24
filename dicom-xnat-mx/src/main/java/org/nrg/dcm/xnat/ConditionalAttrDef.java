/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ConditionalAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Conditional attribute definition that extracts string values from DICOM attributes using rules.
 * <p>
 * This implementation evaluates rules in order until one produces a non-null, non-empty value.
 * The extracted value can optionally be formatted using a format string before being returned.
 * </p>
 */
public class ConditionalAttrDef extends AbstractConditionalAttrDef<String> {
	private final static String NULL_FORMAT = "%s";
	private final Logger logger = LoggerFactory.getLogger(ConditionalAttrDef.class);
	private final String format;

	public ConditionalAttrDef(final String name, final Rule...rules) {
		this(name, NULL_FORMAT, rules);
	}

	public ConditionalAttrDef(final String name, final String format, final Rule...rules) {
		super(name, rules);
		this.format = format;
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public Stream<ExtAttrValue> apply(final String a) throws ExtAttrException {
	    return applyString(a);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String accumulate(final String a, final Map<? extends DicomAttributeIndex,? extends String> m)
	throws NoUniqueValueException {
	    String v = null;
        for (final Rule rule : this) {
            final String val = rule.getValue(m);
            if (val == null || val.isEmpty()) {
                logger.trace("no match for {} in {}", rule, m);
            } else {
                v = format.formatted(val);
                logger.trace("{} obtained value {} from {} on {}",
                        new Object[]{ this, v, rule, m });
                break;
            }
        }
        return combine(a, v);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String combine(final String a1, final String a2) throws NoUniqueValueException {
		return combineUnique(a1, a2);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String identity() { return null; }
}
