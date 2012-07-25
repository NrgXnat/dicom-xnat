/**
 * Copyright (c) 2006,2010-2012 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Map;

import org.nrg.attr.ConversionFailureException;
import org.nrg.attr.ExtAttrDef;
import org.nrg.dcm.DicomAttributeIndex;
import org.nrg.dcm.FixedDicomAttributeIndex;

import com.google.common.base.Strings;

/**
 * Specifies an external (e.g., XNAT) attribute in terms of underlying
 * DICOM attributes.  Includes several ready-to-use subclasses for simple
 * cases:
 * 
 * Text defines an element that has only a single text value,
 *      equal to the value of a single DICOM attribute
 * AttributesOnly defines an element that has only attributes (no text),
 *      each equal to the value of a single DICOM attribute
 * @author Kevin A. Archie <karchie@wustl.edu>
 */
public interface XnatAttrDef extends ExtAttrDef<DicomAttributeIndex,String> {
    public abstract static class Abstract extends ExtAttrDef.Abstract<DicomAttributeIndex,String>
    implements XnatAttrDef {
        public Abstract(final String name, final DicomAttributeIndex...attrs) {
            super(name, attrs);
        }

        public Abstract(final String name, final Integer...attrs) {
            this(name, FixedDicomAttributeIndex.makeIndices(attrs));
        }
    }

    public static class Constant extends ExtAttrDef.Constant<DicomAttributeIndex,String>
    implements XnatAttrDef {
        public Constant(final String name, final String value) {
            super(name,value);
        }
    }

    public static class Empty extends ExtAttrDef.Empty<DicomAttributeIndex,String>
    implements XnatAttrDef {
        public Empty(final String name) { super(name); }
    }
    
    public static class Labeled extends ExtAttrDef.Labeled<DicomAttributeIndex,String>
    implements XnatAttrDef {
        public Labeled(final XnatAttrDef base, final Map<String,String> labels) {
            super(base, labels);
        }

        public Labeled(final XnatAttrDef base, final String[] names, final String[] values) {
            super(base, names, values);
        }

        public Labeled(final XnatAttrDef base, final String name, final String value) {
            super(base, name, value);
        }
    }

    public static class Text extends ExtAttrDef.Text<DicomAttributeIndex,String>
    implements XnatAttrDef {
        public Text(final String name, final DicomAttributeIndex attr, final String format) {
            super(name, attr, format);
        }

        public Text(final String name, final DicomAttributeIndex attr) {
            super(name, attr);
        }

        public Text(final String name, final int tag, final String format) {
            this(name, new FixedDicomAttributeIndex(tag), format);
        }

        public Text(final String name, final int tag) {
            this(name, new FixedDicomAttributeIndex(tag));
        }
    }

    public static final class OptionalWrapper
    extends ExtAttrDef.OptionalWrapper<DicomAttributeIndex,String> implements XnatAttrDef {
        public OptionalWrapper(final XnatAttrDef attr) {
            super(attr);
        }
    }

    /**
     * Defines a translation from one DICOM attribute to one external numeric
     * value; throws an exception if the value is not a valid number
     */
    public static class Real extends ExtAttrDef.Abstract<DicomAttributeIndex,String>
    implements XnatAttrDef {
        private static final double DEFAULT_SCALE = 1.0;
        private double scale = DEFAULT_SCALE;

        protected double convertToDouble(final Map<DicomAttributeIndex,String> attrs)
        throws ConversionFailureException {
            final DicomAttributeIndex tag = getAttrs().get(0);
            if (attrs.get(tag) == null)
                throw new ConversionFailureException(tag, "null", getName(),
                "undefined");
            try {
                return scale * Double.parseDouble(attrs.get(tag));
            } catch (NumberFormatException e) {
                throw new ConversionFailureException(tag, attrs.get(tag), getName(),
                "not valid real number");
            }
        }

        @Override
        public String convertText(final Map<DicomAttributeIndex,String> attrs)
        throws ConversionFailureException {
            assert getAttrs().size() == 1 : "Real attribute must have exactly one tag";
            return Double.toString(convertToDouble(attrs));
        }

        /**
         * Sets a scaling factor to be applied to the value at extraction time.
         * If not set, default scaling factor 1.0 is used.
         * @param scale
         * @return this (for method chaining)
         */
        public Real setScale(final double scale) {
            this.scale = scale;
            return this;
        }
        
        public Real(final String name, final DicomAttributeIndex attr) {
            super(name, attr);
        }   

        public Real(final String name, final int tag) {
            this(name, new FixedDicomAttributeIndex(tag));
        }
    }
    

    /**
     * Defines a translation from one DICOM attribute to one external integer value.
     * Constructor throws ConversionFailureException if the value cannot be converted to an integer
     */
    public static class Int
    extends ExtAttrDef.Abstract<DicomAttributeIndex,String> implements XnatAttrDef {
        private final String defaultValue;

        @Override
        public String convertText(final Map<DicomAttributeIndex,String> attrs)
        throws ConversionFailureException {
            assert getAttrs().size() == 1 : "Integer attribute must have exactly one tag";
            final DicomAttributeIndex tag = getAttrs().get(0);
            final String val = attrs.get(tag);
            if (!Strings.isNullOrEmpty(val)) {
                try {
                    return Integer.toString(Integer.parseInt(val));
                } catch (NumberFormatException e) {
                    try {
                        return Integer.toString((int)Float.parseFloat(val));
                    } catch (NumberFormatException e1) {
                        throw new ConversionFailureException(tag, val, getName(), "cannot be converted to valid integer");
                    }
                }				
            } else if (null != defaultValue) {
                return defaultValue;
            } else {
                throw new ConversionFailureException(tag, "null", getName(), "undefined");				
            }
        }

        public Int(String name, DicomAttributeIndex index) {
            this(name, index, null);
        }

        public Int(String name, int tag) {
            this(name, new FixedDicomAttributeIndex(tag), null);
        }

        public Int(String name, int tag, int defaultValue) {
            this(name, new FixedDicomAttributeIndex(tag), defaultValue);
        }

        public Int(String name, DicomAttributeIndex index, Integer defaultValue) {
            super(name, index);
            this.defaultValue = null == defaultValue ? null : defaultValue.toString();
        }
    }


    /**
     * Defines a translation from DICOM to XML date format
     * Constructor throws ConversionFailureException if value cannot be converted
     */
    public static class Date extends ExtAttrDef.Abstract<DicomAttributeIndex,String>
    implements XnatAttrDef {
        @SuppressWarnings("fallthrough")
        @Override
        public String convertText(final Map<DicomAttributeIndex,String> attrs)
        throws ConversionFailureException {
            final String format = "%1$4s-%2$2s-%3$2s";
            assert getAttrs().size() == 1 : "Date attribute must have exactly one tag";
            final DicomAttributeIndex tag = getAttrs().get(0);
            final String dcm = attrs.get(tag);
            if (dcm == null)
                throw new ConversionFailureException(tag, "null", getName(), "undefined");
            switch (dcm.length()) {
            case 8: // DICOM v. 3.0 and later
                return String.format(format, dcm.substring(0,4), dcm.substring(4,6), dcm.substring(6,8));

            case 10:  // old DICOM
                if (dcm.charAt(4) == '.' && dcm.charAt(7) == '.')
                    return String.format(format, dcm.substring(0,4), dcm.substring(5,7), dcm.substring(8,10));
                // else fall through to throw exception

            default:
                throw new ConversionFailureException(tag, dcm, getName(), "invalid");
            }
        }

        public Date(String name, DicomAttributeIndex index) {
            super(name, index);
        }

        public Date(String name, int tag) { 
            this(name, new FixedDicomAttributeIndex(tag));
        }
    }

    /**
     * Defines a translation from DICOM to XML time format
     * Constructor throws ConversionFailureException if value cannot be converted
     */
    public static class Time extends ExtAttrDef.Abstract<DicomAttributeIndex,String>
    implements XnatAttrDef {
        //   @SuppressWarnings("fallthrough")
        @Override
        public String convertText(final Map<DicomAttributeIndex,String> attrs)
        throws ConversionFailureException {
            final String format = "%1$2s:%2$2s:%3$2s";
            assert getAttrs().size() == 1 : "Time attribute must have exactly one tag";
            final DicomAttributeIndex tag = getAttrs().get(0);
            final String dcm = attrs.get(tag);
            if (dcm == null)
                throw new ConversionFailureException(tag, "null", getName(), "undefined");
            if (dcm.indexOf(':') > 0) {
                // looks like old DICOM format
                if (dcm.length() >= 8 && dcm.charAt(2) == ':' && dcm.charAt(4) == ':')
                    return dcm.substring(0,9);    // essentially same as XML format
            } else if (dcm.length() >= 6) {
                return String.format(format, dcm.substring(0,2), dcm.substring(2,4), dcm.substring(4,6));
            }
            throw new ConversionFailureException(tag, dcm, getName(), "invalid");
        }

        public Time(String name, DicomAttributeIndex index) {
            super(name, index);
        }

        public Time(String name, int tag) {
            this(name, new FixedDicomAttributeIndex(tag));
        }
    }

    /**
     * Defines an external attribute for which the value element will
     * have no text, only attributes.
     */
    public static class AttributesOnly
    extends ExtAttrDef.AttributesOnly<DicomAttributeIndex,String> implements XnatAttrDef{
        public AttributesOnly(String name, String[] attrs, DicomAttributeIndex[] tags) {
            super(name,attrs,tags);
        }

        public AttributesOnly(String name, String[] attrs, Integer[] tags) {
            this(name, attrs, FixedDicomAttributeIndex.makeIndices(tags));
        }

        public AttributesOnly(String name, String attr, Integer tag) {
            this(name, new String[]{attr}, new Integer[]{tag});
        }
    }

    public static class ValueWithAttributes
    extends ExtAttrDef.TextWithAttributes<DicomAttributeIndex,String> implements XnatAttrDef {
        public ValueWithAttributes(String name, DicomAttributeIndex textindex,
                final String[] attrs, final DicomAttributeIndex...indices) {
            super(name, textindex, attrs, indices);
        }

        public ValueWithAttributes(String name, DicomAttributeIndex texti, final String attr, final DicomAttributeIndex...indices) {
            super(name, texti, new String[]{attr}, indices);
        }

        public ValueWithAttributes(String name, Integer valuev, final String[] attrs, final Integer[] nattrs) {
            this(name, new FixedDicomAttributeIndex(valuev), attrs, FixedDicomAttributeIndex.makeIndices(nattrs));
        }

        public ValueWithAttributes(String name, Integer valuev, String attr, Integer...tags) {
            this(name, valuev, new String[]{attr}, tags);
        }
    }
}
