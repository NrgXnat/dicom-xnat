/*
 * dicom-xnat-util: org.nrg.dcm.Extractor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm;

import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.util.SortedSet;

/**
 * 
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public interface Extractor {
    String extract(DicomObjectI o);
    SortedSet<Integer> getTags();
}
