/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.XRayTubeCurrentAttribute
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.xnat;

import java.util.Arrays;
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

class XRayTubeCurrentAttribute extends XnatAttrDef.Abstract<Double> {
    private final Logger logger = LoggerFactory.getLogger(XRayTubeCurrentAttribute.class);

    public XRayTubeCurrentAttribute(final String name, final String modality, int functionalSequenceTag) {
        super(name,
                DicomAttributes.chain(modality + "_XRayTubeCurrent", Tag.XRayTubeCurrent, functionalSequenceTag),
                DicomAttributes.chain(modality + "_XRayTubeCurrent_mA", Tag.XRayTubeCurrentInmA, functionalSequenceTag),
                DicomAttributes.chain(modality + "_XRayTubeCurrent_uA", Tag.XRayTubeCurrentInuA, functionalSequenceTag));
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
                    if (name.endsWith("Current") || name.endsWith("Current_mA")) {
                        dv = Double.parseDouble(v);
                    } else if (name.endsWith("Current_uA")) {
                        dv = Double.parseDouble(v)/1000.0;
                    }
                    break;
                } catch (NumberFormatException e) {
                    logger.debug("couldn't parse x-ray tube current from " + v, e);
                    cfe = new ConversionFailureException(this, me.getKey(), v, "not a valid number");
                }
            }
        }
        if (null == dv) {
            if (null == cfe) {
                return a;
            } else {
                throw cfe;
            }
        } else if (null == a || a.equals(dv)) {
            return dv;
        } else {
            throw new NoUniqueValueException(this, Arrays.asList(a, dv));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double combine(final Double a1, final Double a2) throws ExtAttrException {
        return combineUnique(a1, a2);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double identity() { return null; }
}
