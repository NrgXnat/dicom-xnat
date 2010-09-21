/**
 * Copyright (c) 2010 Washington University
 */
package org.nrg.dcm;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.dcm4che2.data.UID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public final class SOPModel {
	private SOPModel() {}

	private final static String SERIES_TO_SCAN = "/series-scans.properties";

	private final static Map<String,String> SOP_TO_SCAN_TYPE = buildSOPtoScanType();
	
	private final static String[] LEAD_SCAN_TYPES = {
		"mrScanData",
		"petScanData",
		"ctScanData",
		"xaScanData",
		"usScanData",
		"rtScanData",
		"crScanData",
		"optScanData",
		"scScanData",
		"otherDicomScanData"
	};

	private static Map<String,String> buildSOPtoScanType() {
		final Logger logger = LoggerFactory.getLogger(SOPModel.class);
		try {
			final Properties p = new Properties();
			final InputStream in = SOPModel.class.getResourceAsStream(SERIES_TO_SCAN);
			if (null == in) {
				throw new RuntimeException("resource " + SERIES_TO_SCAN + " not found");
			}
			try {
				p.load(in);
			} finally {
				in.close();
			}

			final Class<UID> uidClass = UID.class;

			final Map<String,String> m = new HashMap<String,String>();
			for (final Map.Entry<Object,Object> me : p.entrySet()) {
				final String uidName = me.getKey().toString();
				try {
					final Field f = uidClass.getDeclaredField(uidName);
					m.put(f.get(null).toString(), me.getValue().toString());
					logger.trace("{} ({})", me, f);
				} catch (NoSuchFieldException e) {
					// If no UID label matches, it might be a raw UID.
					m.put(uidName, me.getValue().toString());
					logger.trace("{}", me);
				}
			}
			return Collections.unmodifiableMap(m);
		} catch (IllegalAccessException e) {
			throw new RuntimeException("Unable to initialize SOP to XNAT model conversion", e);
		} catch (IOException e) {
			throw new RuntimeException("Unable to initialize SOP to XNAT model conversion", e);
		}
	}
	
	private static <T> T getLead(final T[] options, final Collection<? extends T> values) {
		for (final T t : options) {
			if (values.contains(t)) {
				return t;
			}
		}
		return null;
	}

	
	/**
	 * Returns the XSD type of the XNAT scan model for a series
	 * containing the given SOP Class UIDs.
	 * @param sopClassUIDs
	 * @return XNAT scan model type (with no namespace prefix)
	 */
	public static String getScanType(final String...sopClassUIDs) {
		return getScanType(Arrays.asList(sopClassUIDs));
	}
	
	/**
	 * Returns the XSD type of the XNAT scan model for a series
	 * containing the given SOP Class UIDs.
	 * @param sopClassUIDs
	 * @return XNAT scan model type (with no namespace prefix)
	 */
	public static String getScanType(final Iterable<String> sopClassUIDs) {
		final Set<String> scanTypes = new LinkedHashSet<String>();
		for (final String uid : sopClassUIDs) {
			scanTypes.add(SOP_TO_SCAN_TYPE.get(uid));
		}
		return getLead(LEAD_SCAN_TYPES, scanTypes);		
	}
}
