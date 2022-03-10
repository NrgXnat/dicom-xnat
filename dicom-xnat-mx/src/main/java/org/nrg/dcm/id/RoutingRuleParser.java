package org.nrg.dcm.id;

import lombok.extern.slf4j.Slf4j;
import org.nrg.dcm.Extractor;
import org.nrg.dcm.MatchedPatternExtractorWithLengthLimit;
import org.nrg.dcm.MatchedPatternExtractorWithReplacement;

import javax.annotation.Nullable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class RoutingRuleParser  {

    @Nullable
    public Extractor parseDicomRuleToExtractor( final String rule) {
        final DicomPatternRuleMetaData md = parseDicomRule( rule.trim());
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
    private DicomPatternRuleMetaData parseDicomRule(final String rule) {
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

}
