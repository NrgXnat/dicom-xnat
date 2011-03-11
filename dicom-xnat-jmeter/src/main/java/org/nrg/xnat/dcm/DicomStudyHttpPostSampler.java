/**
 * Copyright (c) 2011 Washington University
 */
package org.nrg.xnat.dcm;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Authenticator;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Set;

import org.apache.jmeter.samplers.AbstractSampler;
import org.apache.jmeter.samplers.Entry;
import org.apache.jmeter.samplers.SampleResult;
import org.apache.jmeter.samplers.Sampler;
import org.dcm4che2.data.BasicDicomObject;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.data.Tag;
import org.dcm4che2.data.TransferSyntax;
import org.dcm4che2.data.VR;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.io.DicomOutputStream;
import org.nrg.net.SimpleAuthenticator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.common.collect.Sets;

/**
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public class DicomStudyHttpPostSampler extends AbstractSampler implements Sampler {
    public static final String SAMPLER_TITLE = "HTTP POST DICOM to XNAT";

    private static final long serialVersionUID = 1323134859515495593L;
    private static final String DEFAULT_TRANSFER_SYNTAX = TransferSyntax.ImplicitVRLittleEndian.uid();
    private static final String PROPERTY_BASE_URL = "DicomStudyHttpPostSampler.baseURL";
    private static final String PROPERTY_IMPORT_URI = "DicomStudyHttpPostSampler.importURI";
    private static final String PROPERTY_USER = "DicomStudyHttpPostSampler.user";
    private static final String PROPERTY_PASSWORD = "DicomStudyHttpPostSampler.password";
    private static final String PROPERTY_TEMPLATE_FILE = "DicomStudyHttpPostSampler.templateFile";
    private static final String PROPERTY_DATA_COUNTS = "DicomStudyHttpPostSampler.dataCounts";
    private static final String PROPERTY_DOES_COMMIT = "DicomStudyHttpPostSampler.doesCommit";
    private static final UIDGenerator uidGenerator = new UIDGenerator();

    private final Logger logger = LoggerFactory.getLogger(DicomStudyHttpPostSampler.class);

    public DicomStudyHttpPostSampler() {
        this.setName(SAMPLER_TITLE);
    }

    public String getBaseURL() {
        return getPropertyAsString(PROPERTY_BASE_URL);
    }

    public String setBaseURL(final String url) {
        final String old = getBaseURL();
        setProperty(PROPERTY_BASE_URL, url);
        return old;
    }

    public String getImportURI() {
        return getPropertyAsString(PROPERTY_IMPORT_URI);
    }

    public String setImportURI(final String uri) {
        final String old = getImportURI();
        setProperty(PROPERTY_IMPORT_URI, uri);
        return old;
    }

    public String getUser() {
        return getPropertyAsString(PROPERTY_USER);
    }

    public String setUser(final String u) {
        final String old = getUser();
        setProperty(PROPERTY_USER, u);
        return old;
    }

    public String getPassword() {
        return getPropertyAsString(PROPERTY_PASSWORD);
    }

    public String setPassword(final String p) {
        final String old = getPassword();
        setProperty(PROPERTY_PASSWORD, p);
        return old;
    }

    public String getTemplate() {
        return getPropertyAsString(PROPERTY_TEMPLATE_FILE);
    }

    public String setTemplate(final String path) {
        final String old = getTemplate();
        setProperty(PROPERTY_TEMPLATE_FILE, path);
        return old;
    }

    public String getCounts() {
        return getPropertyAsString(PROPERTY_DATA_COUNTS);
    }

    public int[] getCountsArray() {
        final String s = getCounts();
        if (Strings.isNullOrEmpty(s)) {
            return new int[0];
        }
        final String[] ss = s.split(",");
        final int[] counts = new int[ss.length];
        for (int i = 0; i < ss.length; i++) {
            counts[i] = Integer.parseInt(ss[i]);
        }
        return counts;
    }

    public String setCounts(final String counts) {
        final String old = getCounts();
        setProperty(PROPERTY_DATA_COUNTS, counts);
        return old;
    }

    public boolean getDoesCommit() {
        return getPropertyAsBoolean(PROPERTY_DOES_COMMIT);
    }

    public boolean setDoesCommit(final boolean doesCommit) {
        final boolean old = getDoesCommit();
        setProperty(PROPERTY_DOES_COMMIT, doesCommit);
        return old;
    }

    private final DicomObject read(final File f) throws IOException {
        IOException ioexception = null;
        final DicomInputStream dis = new DicomInputStream(f);
        try {
            return dis.readDicomObject();
        } catch (IOException e) {
            throw ioexception = e;
        } finally {
            try {
                dis.close();
            } catch (IOException e) {
                throw null == ioexception ? e : ioexception;
            }
        }
    }

    /* (non-Javadoc)
     * @see org.apache.jmeter.samplers.Sampler#sample(org.apache.jmeter.samplers.Entry)
     */
    public SampleResult sample(final Entry entry) {
        Authenticator.setDefault(new SimpleAuthenticator(getUser(), getPassword()));
        final URL importURL;
        try {
            importURL = new URL(getPropertyAsString(PROPERTY_BASE_URL) + getPropertyAsString(PROPERTY_IMPORT_URI));
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("must specify destination URL", e);
        }
        final File template = new File(getPropertyAsString(PROPERTY_TEMPLATE_FILE));
        final int[] counts = getCountsArray();
        if (null == counts) {
            throw new IllegalArgumentException("must specify study/series size");
        }

        final Set<String> uris = Sets.newLinkedHashSet();
        final SampleResult result = new SampleResult();
        result.setSampleLabel(SAMPLER_TITLE);
        result.setDataType(SampleResult.TEXT);
        result.setSamplerData(Arrays.toString(counts));

        result.sampleStart();
        try {
            final String studyInstanceUID = uidGenerator.call();
            for (int series = 0; series < counts.length; series++) {
                final String seriesInstanceUID = uidGenerator.call();
                for (int instance = 0; instance < counts[series]; instance++) {
                    final String sopInstanceUID = uidGenerator.call();

                    final DicomObject o = read(template);
                    final String tsuid = o.getString(Tag.TransferSyntaxUID, DEFAULT_TRANSFER_SYNTAX);

                    o.putString(Tag.StudyInstanceUID, VR.UI, studyInstanceUID);
                    o.putString(Tag.SeriesInstanceUID, VR.UI, seriesInstanceUID);
                    o.putInt(Tag.SeriesNumber, VR.IS, series);
                    o.putString(Tag.SOPInstanceUID, VR.UI, sopInstanceUID);
                    o.putInt(Tag.InstanceNumber, VR.IS, instance);

                    final DicomObject fmi = new BasicDicomObject();
                    fmi.initFileMetaInformation(o.getString(Tag.SOPClassUID), sopInstanceUID, tsuid);

                    IOException ioexception = null;
                    final HttpURLConnection c = (HttpURLConnection)importURL.openConnection();
                    try {
                        c.setRequestMethod("POST");
                        c.setDoInput(true);
                        c.setDoOutput(true);
                        final DicomOutputStream dos = new DicomOutputStream(c.getOutputStream());
                        // TODO: bandwidth limitation?
                        try {
                            dos.writeFileMetaInformation(fmi);
                            dos.writeDataset(o, tsuid);
                        } catch (IOException e) {
                            throw ioexception = e;
                        } finally {
                            try {
                                dos.close();
                            } catch (IOException e) {
                                throw ioexception = null == ioexception ? e : ioexception;
                            }
                        }
                        if (c.getResponseCode() >= 400) {
                            System.out.println(String.format("Request FAILED for %s series %d instance %d: %s",
                                    studyInstanceUID, series, instance, c.getResponseMessage()));
                            final BufferedReader reader = new BufferedReader(new InputStreamReader(c.getErrorStream()));
                            try {
                                String line;
                                while (null != (line = reader.readLine())) {
                                    System.out.println(line);
                                }
                                result.setSuccessful(false);
                                return result;
                            } catch (IOException e) {
                                throw ioexception = e;
                            } finally {
                                try {
                                    reader.close();
                                } catch (IOException e) {
                                    throw ioexception = null == ioexception ? e : ioexception;
                                }
                            }
                        } else {
                            final BufferedReader reader = new BufferedReader(new InputStreamReader(c.getInputStream()));
                            try {
                                String line;
                                while (null != (line = reader.readLine())) {
                                    uris.add(line);
                                }
                            } catch (IOException e) {
                                throw ioexception = e;
                            } finally {
                                try {
                                    reader.close();
                                } catch (IOException e) {
                                    throw ioexception = null == ioexception ? e : ioexception;
                                }
                            }
                        }
                    } finally {
                        c.disconnect();
                    }
                }
            }
            if (getDoesCommit()) {
                for (final String uri : uris) {
                    final StringBuilder sb = new StringBuilder(getBaseURL());
                    if ('/' != uri.charAt(0)) {
                        sb.append("/");
                    }
                    sb.append(uri);
                    sb.append("?action=commit");
                    final URL commitURL = new URL(sb.toString());
                    IOException ioexception = null;
                    final HttpURLConnection c = (HttpURLConnection)commitURL.openConnection();
                    try {
                        c.setRequestMethod("POST");
                        if (c.getResponseCode() >= 400) {
                            System.out.println("commit request for " + uri + " FAILED: " + c.getResponseMessage());
                            final BufferedReader reader = new BufferedReader(new InputStreamReader(c.getErrorStream()));
                            try {
                                String line;
                                while (null != (line = reader.readLine())) {
                                    System.out.println(line);
                                }
                            } catch (IOException e) {
                                throw ioexception = e;
                            } finally {
                                try {
                                    reader.close();
                                } catch (IOException e) {
                                    throw ioexception = null == ioexception ? e : ioexception;
                                }
                            }
                            result.setSuccessful(false);
                            return result;
                        }
                    } finally {
                        c.disconnect();
                    }
                }
            }
            System.out.println("received URIs " + uris);
            result.setResponseData(Joiner.on(",").join(uris), Charset.defaultCharset().name());
            result.setResponseCodeOK();
            result.setSuccessful(true);
        } catch (Throwable t) {
            System.err.println("failed to send DICOM file");
            t.printStackTrace(System.err);
            logger.info("unable to send DICOM file", t);
            result.setSuccessful(false);
        } finally {
            result.sampleEnd();
        }
        return result;
    }
}
