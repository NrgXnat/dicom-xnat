/*
 * web: org.nrg.dcm.id.ClassicDicomObjectIdentifier
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2017, Washington University School of Medicine and Howard Hughes Medical Institute
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.id;

import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.dcm4che2.data.Tag;
import org.nrg.config.entities.Configuration;
import org.nrg.dcm.*;
import org.nrg.dcm.xnat.AbstractConditionalAttrDef;
import org.nrg.xdat.XDAT;
import org.nrg.xdat.security.user.XnatUserProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("WeakerAccess")
@Slf4j
public class XnatDefaultDicomObjectIdentifier extends CompositeDicomObjectIdentifier {
	public static final String DICOM_ROUTING_TOOL = "dicom";
	public static final String PROJECT_ROUTING_CONFIG = "projectRules";
	public static final String SUBJECT_ROUTING_CONFIG = "subjectRules";
	public static final String SESSION_ROUTING_CONFIG = "sessionRules";
	public static final String AA_ROUTING_CONFIG = "aaRules";

	private static final ImmutableList<Extractor> attributeExtractors = new ImmutableList.Builder<Extractor>().add(new ContainedAssignmentExtractor(Tag.PatientComments, "AA", Pattern.CASE_INSENSITIVE))
			.add(new ContainedAssignmentExtractor(Tag.StudyComments, "AA", Pattern.CASE_INSENSITIVE))
			.add(new ContainedAssignmentExtractor(Tag.AdditionalPatientHistory, "AA", Pattern.CASE_INSENSITIVE))
			.build();
	private static final ImmutableList<Extractor> sessionExtractors   = new ImmutableList.Builder<Extractor>().add(new ContainedAssignmentExtractor(Tag.PatientComments, "Session", Pattern.CASE_INSENSITIVE))
			.add(new ContainedAssignmentExtractor(Tag.StudyComments, "Session", Pattern.CASE_INSENSITIVE))
			.add(new ContainedAssignmentExtractor(Tag.AdditionalPatientHistory, "Session", Pattern.CASE_INSENSITIVE))
			.add(new TextExtractor(Tag.PatientID))
			.build();
	private static final ImmutableList<Extractor> subjectExtractors   = new ImmutableList.Builder<Extractor>().add(new ContainedAssignmentExtractor(Tag.PatientComments, "Subject", Pattern.CASE_INSENSITIVE))
			.add(new ContainedAssignmentExtractor(Tag.StudyComments, "Subject", Pattern.CASE_INSENSITIVE))
			.add(new ContainedAssignmentExtractor(Tag.AdditionalPatientHistory, "Subject", Pattern.CASE_INSENSITIVE))
			.add(new TextExtractor(Tag.PatientName))
			.build();

	public XnatDefaultDicomObjectIdentifier(final String name, final XnatUserProvider userProvider, final DicomProjectIdentifier identifier) {
		super(name, identifier, subjectExtractors, sessionExtractors, attributeExtractors);
		setUserProvider(userProvider);
	}

	public XnatDefaultDicomObjectIdentifier(final String name, final XnatUserProvider userProvider, final DicomProjectIdentifier identifier, final Iterable<Extractor> subjectExtractors,
											final Iterable<Extractor> sessionExtractors,
											final Iterable<Extractor> attributeExtractors) {
		super(name, identifier, subjectExtractors, sessionExtractors, attributeExtractors);
		setUserProvider(userProvider);
	}

	@Override
	@Nullable
	protected List<Extractor> getDynamicExtractors(ExtractorType type) {
    	return getExtractorsFromConfig(type);
	}

	@Nullable
	public static List<Extractor> getExtractorsFromConfig(ExtractorType type) {
		return getDicomRuleFromConfig(type, XnatDefaultDicomObjectIdentifier::parseDicomRuleToExtractor);
	}

	@Nullable
	public static List<AbstractConditionalAttrDef.Rule> getRulesFromConfig(ExtractorType type) {
		return getDicomRuleFromConfig(type, XnatDefaultDicomObjectIdentifier::parseDicomRuleToRule);
	}

	@Nullable
	private static <T> List<T> getDicomRuleFromConfig(ExtractorType type, Function<String, T> extractorFn) {
		String config = null;
		switch (type) {
			case PROJECT:
				config = PROJECT_ROUTING_CONFIG;
				break;
			case SUBJECT:
				config = SUBJECT_ROUTING_CONFIG;
				break;
			case SESSION:
				config = SESSION_ROUTING_CONFIG;
				break;
			case AA:
				config = AA_ROUTING_CONFIG;
				break;
		}
		final Configuration configuration = XDAT.getConfigService().getConfig(DICOM_ROUTING_TOOL, config);
		if (configuration == null || !configuration.isEnabled() ||
				!configuration.getStatus().equals(Configuration.ENABLED_STRING) ||
				StringUtils.isBlank(configuration.getContents())) {
			return null;
		}
		try {
			return parseConfig(new StringReader(configuration.getContents()), extractorFn);
		} catch (IOException e) {
			log.error("Unable to parse DICOM routing config for {}", type, e);
			return null;
		}
	}

	@Nonnull
	public static List<Extractor> parseAsExtractors(final Reader source) throws IOException {
    	return parseConfig(source, XnatDefaultDicomObjectIdentifier::parseDicomRuleToExtractor);
	}

	@Nonnull
	public static List<AbstractConditionalAttrDef.Rule> parseAsRules(final Reader source) throws IOException {
		return parseConfig(source, XnatDefaultDicomObjectIdentifier::parseDicomRuleToRule);
	}

	@Nonnull
    private static <T> List<T> parseConfig(final Reader source, Function<String, T> extractorFn)
			throws IOException {
		List<T> extractors = new ArrayList<>();
		try (final BufferedReader reader = new BufferedReader(source)) {
			String line;
			while (null != (line = reader.readLine())) {
				final T extractor = extractorFn.apply(line);
				if (null != extractor) {
					extractors.add(extractor);
				}
			}
		}
		return extractors;
	}

    @Nullable
	public static Extractor parseDicomRuleToExtractor(final String rule) {
		final DicomPatternRuleMetaData md = parseDicomRule(rule);
		if (md == null) {
			return null;
		}
		if (md.target != null && md.repl != null) {
			return new MatchedPatternExtractorWithReplacement(md.tag, md.regexp, md.group, md.target, md.repl);
		} else {
			return new MatchedPatternExtractorWithLengthLimit(md.tag, md.regexp, md.group, 64);
		}
	}

	@Nullable
	public static AbstractConditionalAttrDef.Rule parseDicomRuleToRule(final String rule) {
		final DicomPatternRuleMetaData md = parseDicomRule(rule);
		if (md == null) {
			return null;
		}
		if (md.target != null && md.repl != null) {
			return new AbstractConditionalAttrDef.MatchesPatternWithReplacementRule(new FixedDicomAttributeIndex(md.tag),
					md.regexp, md.group, md.target, md.repl);
		} else {
			return new AbstractConditionalAttrDef.MatchesPatternRule(new FixedDicomAttributeIndex(md.tag),
					md.regexp, md.group);
		}
	}

	@Nullable
	private static DicomPatternRuleMetaData parseDicomRule(final String rule) {
		final Matcher matcher = CUSTOM_RULE_PATTERN.matcher(rule);
		if (matcher.matches()) {
			final int    tag      = Integer.decode("0x" + matcher.group(1) + matcher.group(2));
			final String regexp   = matcher.group(3);
			final String groupIdx = matcher.group(4);
			final int    group    = null == groupIdx ? 1 : Integer.parseInt(groupIdx);
			final String target	  = matcher.group(5);
			final String repl     = matcher.group(6);
			return new DicomPatternRuleMetaData(tag, regexp, group, target, repl);
		} else {
			return null;
		}
	}

	private static class DicomPatternRuleMetaData {
		final int     tag;
		final Pattern regexp;
		final int     group;
		final String  target;
		final String  repl;

		public DicomPatternRuleMetaData(int tag, String regexp, int group, String target, String repl) {
			this.tag = tag;
			this.regexp = Pattern.compile(regexp);
			this.group = group;
			this.target = target;
			this.repl = repl;
		}
	}

	@SuppressWarnings("RegExpRedundantEscape")
	private static final Pattern CUSTOM_RULE_PATTERN =
			Pattern.compile("\\((\\p{XDigit}{4})\\,(\\p{XDigit}{4})\\):(.+?)(?::(\\d+))?(?: t:(.*) r:(.*))?");

    public static List<Extractor> getAAExtractors() { return attributeExtractors; }
    @SuppressWarnings("unused")
    public static List<Extractor> getSessionExtractors() { return sessionExtractors; }
    @SuppressWarnings("unused")
    public static List<Extractor> getSubjectExtractors() { return subjectExtractors; }
}
