/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.xnat;

import java.util.regex.Pattern;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class Labels {
	private Labels() {}
	
    public static boolean isNullOrEmpty(final String s) {
    	return null == s || "".equals(s);
    }
    
    private final static Pattern labelPattern = Pattern.compile("[\\w-]+");
    
    public static boolean isValidLabel(final CharSequence in) {
    	return null != in && labelPattern.matcher(in).matches();
    }
    
    private final static Pattern nonLabelCharsPattern = Pattern.compile("[^\\w-]");
    
    public static String toLabelChars(final CharSequence in) {
    	return null == in ? null : nonLabelCharsPattern.matcher(in).replaceAll("_");
    }
}
