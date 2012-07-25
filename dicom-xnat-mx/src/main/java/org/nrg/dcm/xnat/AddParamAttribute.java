/**
 * Copyright (c) 2012 Washington University
 */
package org.nrg.dcm.xnat;

import java.util.Collections;

import org.nrg.dcm.DicomAttributeIndex;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class AddParamAttribute extends XnatAttrDef.Labeled implements XnatAttrDef {
    public final static String NAME = "parameters/addParam";
    
    /**
     * @param name
     * @param attr
     */
    public AddParamAttribute(final String name, final DicomAttributeIndex attr) {
        super(new XnatAttrDef.Text(NAME, attr), Collections.singletonMap("name", name));
    }

    /**
     * @param name
     * @param attr
     */
    public AddParamAttribute(final String name, final int attr) {
        super(new XnatAttrDef.Text(NAME, attr), Collections.singletonMap("name", name));
    }
}
