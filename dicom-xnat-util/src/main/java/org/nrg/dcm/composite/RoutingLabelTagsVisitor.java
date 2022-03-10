package org.nrg.dcm.composite;

import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Visit the expression and find the referenced tags.
 */
public class RoutingLabelTagsVisitor extends RoutingLabelsBaseVisitor<Integer> {
    private SortedSet<Integer> tags;

    public RoutingLabelTagsVisitor() {
        this.tags = new TreeSet<>();
    }

    public SortedSet<Integer> getTags( RoutingLabelsParser.LineContext ctx) {
        visitCompositeLabel( ctx.composite_label());
        return tags;
    }

    public void visitCompositeLabel(RoutingLabelsParser.Composite_labelContext ctx) {
        for(RoutingLabelsParser.LabelContext lctx: ctx.label()) {
            Integer tag = visitLabel( lctx);
            if( tag != null) tags.add( tag);
        }
    }

    @Override
    public Integer visitLabel( RoutingLabelsParser.LabelContext ctx) {
        if( ctx.reg_exp() != null) {
            return visitReg_exp( ctx.reg_exp());
        }
        else {
            return null;
        }
    }

    @Override
    public Integer visitReg_exp(RoutingLabelsParser.Reg_expContext ctx) {
        return visitTag( ctx.tag());
    }

    @Override
    public Integer visitTag(RoutingLabelsParser.TagContext ctx) {
        String group = ctx.HEX_WORD(0).getText();
        String element = ctx.HEX_WORD(1).getText();
        return getTag( group, element);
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
