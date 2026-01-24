/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.ExposureTimeAttribute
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

import org.dcm4che3.data.Tag;
import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.DicomAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


class ExposureTimeAttribute extends XnatAttrDef.Abstract<Double> {
    private final Logger logger = LoggerFactory.getLogger(ExposureTimeAttribute.class);

    public ExposureTimeAttribute(final String name, final String modality, int functionalSequenceTag) {
        super(name,
                DicomAttributes.chain(modality + "_ExposureTime", Tag.ExposureTime, functionalSequenceTag),
                DicomAttributes.chain(modality + "_ExposureTime_ms", Tag.ExposureTimeInms, functionalSequenceTag),
                DicomAttributes.chain(modality + "_ExposureTime_us", Tag.ExposureTimeInuS, functionalSequenceTag));
        for (final DicomAttributeIndex dai : getAttrs()) {
            makeOptional(dai);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final Double a) throws ExtAttrException {
        return applyDouble(a);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double accumulate(final Double a, final Map<? extends DicomAttributeIndex,? extends String> m)
    throws ExtAttrException {
        Double dv = null;
        ConversionFailureException cfe = null;
        for (final Map.Entry<? extends DicomAttributeIndex,? extends String> me : m.entrySet()) {
            final String v = me.getValue();
            if (v != null && !v.isEmpty()) {
                try {
                    final String name = me.getKey().getAttributeName(null);
                    if (name.endsWith("Time") || name.endsWith("Time_ms")) {
                        dv = Double.parseDouble(v);
                    } else if (name.endsWith("Time_us")) {
                        dv = Double.parseDouble(v)/1000.0;
                    }
                    break;
                } catch (NumberFormatException e) {
                    logger.debug("couldn't parse exposure time from " + v, e);
                    cfe = new ConversionFailureException(this, me.getKey(), v, "not a valid number");
                }
            }
        }
        if (null == dv) {
            if (null != cfe) {
                throw cfe;
            } else {
                return a;
            }
        } else if (null == a || a.equals(dv)) {
            return dv;
        } else {
            throw new NoUniqueValueException(this, List.of(a, dv));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double combine(final Double a1, final Double a2) throws NoUniqueValueException {
        return combineUnique(a1, a2);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double identity() { return null; }
}
