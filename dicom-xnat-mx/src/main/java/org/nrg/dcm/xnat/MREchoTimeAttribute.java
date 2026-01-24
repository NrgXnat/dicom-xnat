/*
 * dicom-xnat-mx: org.nrg.dcm.xnat.MREchoTimeAttribute
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.xnat;

import static org.nrg.dcm.NamedAttributes.EchoNumbers;
import static org.nrg.dcm.NamedAttributes.EchoTime;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.nrg.attr.BasicExtAttrValue;
import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrException;
import org.nrg.attr.ExtAttrValue;
import org.nrg.attr.NoUniqueValueException;
import org.nrg.dcm.DicomAttributeIndex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Multiplex attribute for Echo Time (TE).  If multiple values are present, this is
 * a multiecho scan, and the values go into parameters/addParam fields named
 * MultiEcho_TE{EchoNumber} instead of parameters/te.
 *
 */
public final class MREchoTimeAttribute extends XnatAttrDef.Abstract<Map<Integer,Double>> {
    private static final String meFormat = "MultiEcho_TE%d";
    private final Logger logger = LoggerFactory.getLogger(MREchoTimeAttribute.class);

    /**
     * Creates a new instance of the class.
     */
    public MREchoTimeAttribute() {
        super("parameters/te", EchoTime, EchoNumbers);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<Integer,Double> identity() { return new TreeMap<>(); }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<Integer,Double> accumulate(final Map<Integer,Double> a, final Map<? extends DicomAttributeIndex,? extends String> m)
            throws ExtAttrException {
        final String sTE = m.get(EchoTime);
        if (null == sTE) {
            return a;
        }
        final Double te;
        try {
            te = Double.parseDouble(sTE);
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(this, EchoTime, sTE, getName(), "not valid real number");
        }
        final String sEchoNum = m.get(EchoNumbers);
        int echoNum;
        if (sEchoNum == null || sEchoNum.isEmpty()) {
            echoNum = 0;
        } else {
            try {
                echoNum = Integer.parseInt(sEchoNum);
            } catch (NumberFormatException e) {
                logger.error("unable to parse DICOM attribute Echo Numbers", e);
                echoNum = 0;
            }
        }
        if (!a.containsKey(echoNum)) {
            a.put(echoNum, te);
            return a;
        } else if (te.equals(a.get(echoNum))) {
            return a;
        } else {
            throw new NoUniqueValueException(this, List.of(a.get(echoNum), te));    // TODO: include echo number in exception?
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<Integer,Double> combine(final Map<Integer,Double> a1, final Map<Integer,Double> a2) throws ExtAttrException {
        final SortedSet<Integer> echoNums = new TreeSet<>(a1.keySet());
        echoNums.retainAll(a2.keySet());
        for (final Integer n : echoNums) {
            if (!Objects.equals(a1.get(n), a2.get(n))) {
                throw new NoUniqueValueException(this, List.of(a1, a2));
            }
        };
        a1.putAll(a2);
        return a1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final Map<Integer,Double> a) throws ExtAttrException {
        if (a.isEmpty()) {
            throw new NoUniqueValueException(this);
        } else if (1 == a.size()) {
            return a.values().stream()
                    .map(String::valueOf)
                    .map(v -> new BasicExtAttrValue(getName(), v));
        } else {
            return a.entrySet().stream()
                    .map(me -> new BasicExtAttrValue("parameters/addParam",
                            String.valueOf(me.getValue()), Map.of("name", meFormat.formatted(me.getKey()))));
        }
    }
}
