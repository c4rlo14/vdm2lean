package vdm2lean.tr.patterns;

import vdm2lean.tr.MappableNode;

/**
 * Interface for record pattern context creation awareness across the AST (e.g. mk_R(x,y)). Various patterns, binds and lists
 * have this within their implemented interface to enable TRExpression to have a single record-context aware
 * method with whichever implementer of this interface as a parameter for the context.  
 */
public interface TRPatternContext extends MappableNode {
    public boolean needsPatternContext();
    public String patternContextTranslate(String varName);
}
