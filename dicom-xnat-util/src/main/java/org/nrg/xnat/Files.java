/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.xnat;

import java.io.File;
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
	
	private final static String SCANS_DIR_NAME = "SCANS";
	
	public final static String FORMAT_DICOM = "DICOM";
	
	/**
	 * Makes a File record for the provided named image file in the indicated scan,
	 * using the canonical XNAT directory structure.
	 * @param sessionDirectory root directory for the containing session
	 * @param scan name of the scan containing the image file
	 * @param name name of the image file
	 * @return image File in the proper location
	 */
	public static File getImageFile(final File sessionDirectory, final String scan, final String format, final String name) {
	    final File scansDir = new File(sessionDirectory, SCANS_DIR_NAME);
	    final File scanDir = new File(scansDir, scan);
	    final File dataDir = new File(scanDir, format);
	    return new File(dataDir, name);
	}
}
