/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.xnat;

import java.util.regex.Pattern;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public final class Files {
	private Files() {}
	
	private static final String nonFileCharRE = "[^\\w.-]";
	private static final String fileNameRE = "[\\w.-]+";
	
	private final static Pattern nonFileCharsPattern = Pattern.compile(nonFileCharRE);
	private static final Pattern fileNamePattern = Pattern.compile(fileNameRE);

	
	public static String toFileNameChars(final CharSequence s) {
		return null == s ? null : nonFileCharsPattern.matcher(s).replaceAll("_");
	}
	
	public static boolean isValidFilename(final CharSequence s) {
		return null != s && fileNamePattern.matcher(s).matches();
	}
}
