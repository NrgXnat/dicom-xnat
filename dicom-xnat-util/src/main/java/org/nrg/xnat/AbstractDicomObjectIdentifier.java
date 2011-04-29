package org.nrg.xnat;


import java.util.Arrays;
import java.util.List;
import java.util.SortedSet;
import java.util.regex.Pattern;

import org.dcm4che2.data.DicomObject;
import org.dcm4che2.data.Tag;
import org.nrg.dcm.ChainExtractor;
import org.nrg.dcm.ContainedAssignmentExtractor;
import org.nrg.dcm.Extractor;
import org.nrg.dcm.TextExtractor;

import com.google.common.collect.ImmutableSortedSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

/**
 * 
 * @author Kevin A. Archie <karchie@wustl.edu>
 *
 */
public abstract class AbstractDicomObjectIdentifier<ProjectT> implements DicomObjectIdentifier<ProjectT> {
    private final Extractor aaExtractor = new ChainExtractor(
            new ContainedAssignmentExtractor(Tag.PatientComments, "AA", Pattern.CASE_INSENSITIVE),
            new ContainedAssignmentExtractor(Tag.StudyComments, "AA", Pattern.CASE_INSENSITIVE));

    private final List<Extractor> projectExtractors = Lists.newArrayList(
            new ContainedAssignmentExtractor(Tag.PatientComments, "Project", Pattern.CASE_INSENSITIVE),
            new ContainedAssignmentExtractor(Tag.StudyComments, "Project", Pattern.CASE_INSENSITIVE),
            new TextExtractor(Tag.StudyDescription),
            new TextExtractor(Tag.AccessionNumber));

    private final Extractor sessionExtractor = new ChainExtractor(
            new ContainedAssignmentExtractor(Tag.PatientComments, "Session", Pattern.CASE_INSENSITIVE),
            new ContainedAssignmentExtractor(Tag.StudyComments, "Session", Pattern.CASE_INSENSITIVE),
            new TextExtractor(Tag.PatientID));

    private final Extractor subjectExtractor = new ChainExtractor(
            new ContainedAssignmentExtractor(Tag.PatientComments, "Subject", Pattern.CASE_INSENSITIVE),
            new ContainedAssignmentExtractor(Tag.StudyComments, "Subject", Pattern.CASE_INSENSITIVE),
            new TextExtractor(Tag.PatientName));

    /**
     * Get the project name for the given alias
     * @param alias project name or alias
     * @return project object for the given alias
     */
    protected abstract ProjectT getProject(final String alias);
    
    protected void addProjectExtractors(final Extractor...extractors) {
        projectExtractors.addAll(Arrays.asList(extractors));
    }

    /*
     * (non-Javadoc)
     * @see org.nrg.xnat.DicomObjectIdentifier#getProject(org.dcm4che2.data.DicomObject)
     */
    public ProjectT getProject(DicomObject o) {
        for (final Extractor extractor : projectExtractors) {
            final String v = extractor.extract(o);
            if (null != v) {
                final ProjectT project = getProject(v);
                if (null != project) {
                    return project;
                }
            }
        }
        return null;
    }

    /*
     * (non-Javadoc)
     * @see org.nrg.xnat.DicomObjectIdentifier#getSessionLabel(org.dcm4che2.data.DicomObject)
     */
    public String getSessionLabel(final DicomObject o) {
        final String s = sessionExtractor.extract(o);
        return Labels.toLabelChars(s);
    }

    /*
     * (non-Javadoc)
     * @see org.nrg.xnat.DicomObjectIdentifier#getSubjectLabel(org.dcm4che2.data.DicomObject)
     */
    public String getSubjectLabel(final DicomObject o) {
        final String s = subjectExtractor.extract(o);
        return Labels.toLabelChars(s);
    }
    
    /*
     * (non-Javadoc)
     * @see org.nrg.xnat.DicomObjectIdentifier#getTags()
     */
    public SortedSet<Integer> getTags() {
        final SortedSet<Integer> tags = Sets.newTreeSet();
        tags.addAll(aaExtractor.getTags());
        for (final Extractor extractor : projectExtractors) {
            tags.addAll(extractor.getTags());
        }
        tags.addAll(subjectExtractor.getTags());
        tags.addAll(sessionExtractor.getTags());
        return ImmutableSortedSet.copyOf(tags);
    }

    private static final Pattern TRUE = Pattern.compile("t(?:rue)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern FALSE = Pattern.compile("f(?:alse)?", Pattern.CASE_INSENSITIVE);

    /*
     * (non-Javadoc)
     * @see org.nrg.xnat.DicomObjectIdentifier#requestsAutoarchive(org.dcm4che2.data.DicomObject)
     */
    public final Boolean requestsAutoarchive(final DicomObject o) {
        final String aa = aaExtractor.extract(o);
        if (null == aa) {
            return null;
        } else if (TRUE.matcher(aa).matches()) {
            return true;
        } else if (FALSE.matcher(aa).matches()) {
            return false;
        } else {
            return null;
        }
    }
}
