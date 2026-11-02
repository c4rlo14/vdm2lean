package vdm2lean.ln.definitions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.definitions.TCValueDefinition;
import com.fujitsu.vdmj.tc.patterns.TCPattern;

import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.patterns.LeanPatternVisitor;
import vdm2lean.ln.types.LeanTypeVisitor;

public class LNValueDefinition extends LNDefinition
{
    public final TCValueDefinition vdm;
    
    public LNValueDefinition(TCValueDefinition vdm)
    {
        this.vdm = vdm;
    }

    @Override
    public List<LeanDecl> toLean()
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();

        TCPattern pattern = vdm.pattern;
        String vname = pattern.apply(new LeanPatternVisitor(), null);

        if (vname == null || vname.equals("_"))
        {
            result.add(new LeanUnsupportedDecl(
                "value pattern " + pattern.getClass().getSimpleName(), source()));

            return result;
        }

        LeanType type = vdm.type.apply(new LeanTypeVisitor(), null);

        if (type instanceof Unsupported)
        {
            result.add(new LeanUnsupportedDecl(
                "value " + vname + ": " + ((Unsupported)type).reason(), source()));

            return result;
        }

        LeanExprVisitor ev = new LeanExprVisitor();
        LeanExpr body = vdm.exp.apply(ev, null);

        if (!ev.problems.isEmpty())
        {
            result.add(new LeanUnsupportedDecl(
                "value " + vname + ": " + ev.problems.get(0).reason(), source()));

            return result;
        }

        LeanDef def = new LeanDef(vname, type, body, source());
        def.attributes.add("vdm");
        result.add(def);

        return result;
    }

    private String source()
    {
        return vdm.toString().replace('\n', ' ').trim() + "  [" + vdm.location + "]";
    }

    @Override
    public String toString()
    {
        return "LNValueDefinition(" + vdm.pattern + " : " + vdm.type + ")";
    }
}
