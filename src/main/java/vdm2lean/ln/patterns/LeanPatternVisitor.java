package vdm2lean.ln.patterns;

import com.fujitsu.vdmj.tc.patterns.TCIdentifierPattern;
import com.fujitsu.vdmj.tc.patterns.TCIgnorePattern;
import com.fujitsu.vdmj.tc.patterns.TCPattern;
import com.fujitsu.vdmj.tc.patterns.TCQuotePattern;
import com.fujitsu.vdmj.tc.patterns.visitors.TCPatternVisitor;

import vdm2lean.lean.LeanName;

/** A pattern in a binding position becomes a Lean binder name, or nothing at all */
public class LeanPatternVisitor extends TCPatternVisitor<String, Object>
{
    @Override
    public String caseIdentifierPattern(TCIdentifierPattern node, Object arg)
    {
        return LeanName.of(node.name.getName());
    }

    @Override
    public String caseIgnorePattern(TCIgnorePattern node, Object arg)
    {
        return "_";
    }

    @Override
    public String casePattern(TCPattern node, Object arg)
    {
        return null;
    }

    @Override
    public String caseQuotePattern(TCQuotePattern node, Object arg)
    {
        return "." + LeanName.of(node.value.value);
    }
}
