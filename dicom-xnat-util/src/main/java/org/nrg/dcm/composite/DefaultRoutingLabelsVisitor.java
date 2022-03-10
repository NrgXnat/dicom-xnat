package org.nrg.dcm.composite;

import org.antlr.v4.runtime.tree.ParseTree;
import org.dcm4che2.data.DicomObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Process line from RoutingLabels grammar.
 *
 * The entry point is String visitLine( LineContext ctx) where ctx is the lineContext from the parser.
 * The returned value is the value of the concatenation of sub strings.
 * Sub-strings are literal strings or the result of processing the regular expression on the value in a tag.
 * The value of the processed tag is the following:
 * 1. The value of the tag as processed by the regular expression and replacement (if replacement is present).
 * 2. The default value if the tag is missing and a default value is specified.
 * 3. The literal string "unk" if the tag is missing and a default is not specified.
 */
public class DefaultRoutingLabelsVisitor extends RoutingLabelsBaseVisitor<String> {
    private final DicomObject dicomObject;

    public DefaultRoutingLabelsVisitor(DicomObject dicomObject) {
        this.dicomObject = dicomObject;
    }

    @Override
    public String visitLine( RoutingLabelsParser.LineContext ctx) {
        return visitComposite_label( ctx.composite_label());
    }

    @Override
    public String visitComposite_label( RoutingLabelsParser.Composite_labelContext ctx) {
        StringBuilder sb = new StringBuilder();
        for(RoutingLabelsParser.LabelContext lctx: ctx.label()) {
            sb.append( visitLabel( lctx));
        }
        return sb.toString();
    }

    @Override public String visitGroup_index( RoutingLabelsParser.Group_indexContext ctx) {
        return ctx.INT().getText();
    }

    @Override
    public String visitLabel( RoutingLabelsParser.LabelContext ctx) {
        if( ctx.reg_exp() != null) {
            return visitReg_exp( ctx.reg_exp());
        }
        else if( ctx.string_exp() != null) {
            return visitString_exp( ctx.string_exp());
        }
        else {
            return null;
        }
    }

    @Override
    public String visitReg_exp( RoutingLabelsParser.Reg_expContext ctx) {
        int group = (ctx.group_index() == null)? 1: Integer.parseInt( visitGroup_index( ctx.group_index()));
        String tagValue = visitTag( ctx.tag());
        String label;
        if( tagValue != null) {
            String regex = visitRegex(ctx.regex());
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(tagValue);
            if ((matcher.matches() || matcher.find()) && (matcher.groupCount() >= group)) {
                label = matcher.group(group);
                if (ctx.replacement() != null) {
                    label = doReplacement(ctx.replacement().match_string().getText(), ctx.replacement().replace_string().getText(), label);
                }
            }
            else {
                label = tagValue;
            }
        }
        else {
            if( ctx.default_exp() != null) {
                label = visitDefault_exp( ctx.default_exp());
            }
            else {
                label = "unk";
            }
        }
        return label;
    }

    @Override
    public String visitString_exp( RoutingLabelsParser.String_expContext ctx) {
        return ctx.STRING().getText().replace( "\"", "");
    }

    @Override
    public String visitTag( RoutingLabelsParser.TagContext ctx) {
        String group = ctx.HEX_WORD(0).getText();
        String element = ctx.HEX_WORD(1).getText();
        return dicomObject.getString( getTag( group, element));
    }

    @Override
    public String visitRegex( RoutingLabelsParser.RegexContext ctx) {
        StringBuilder sb = new StringBuilder();
        for( ParseTree pt: ctx.children) {
            sb.append( pt.getText());
        }
        return sb.toString();
    }

    @Override
    public String visitDefault_exp( RoutingLabelsParser.Default_expContext ctx) {
        return visitDefault_string( ctx.default_string());
    }

    @Override
    public String visitDefault_string( RoutingLabelsParser.Default_stringContext ctx) {
        StringBuilder sb = new StringBuilder();
        for( ParseTree pt: ctx.children) {
            sb.append( pt.getText());
        }
        return sb.toString();
    }

    public String doReplacement( String matchString, String replaceString, String label) {
        Pattern pattern = Pattern.compile( matchString);
        Matcher matcher = pattern.matcher( label);
        return matcher.replaceAll( replaceString);
    }

    public static int getTag( String groupString, String elementString) {
        return getTag( Integer.valueOf( groupString, 16), Integer.valueOf( elementString, 16));
    }
    public static int getTag( int group, int element) {
        int tag = group << 16;
        tag += (element & 0x0000FFFF);
        return tag;
    }

}
