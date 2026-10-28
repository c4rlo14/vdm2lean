package vdm2lean.ln.pog;

import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.tc.expressions.TCExpression;

import vdm2lean.lean.LeanAbsorbedDecl;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanInexpressibleDecl;
import vdm2lean.lean.LeanTheorem;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.passes.Environment;

public class ObligationTranslator
{
    public static LeanDecl toLean(ProofObligation ob, Environment env)
    {
        String src = ob.getSource().replace('\n', ' ').trim()
                   + "  [PO " + ob.number + ", " + ob.location + "]";

        switch (Buckets.classify(ob))
        {
            case INEXPRESSIBLE:
                return new LeanInexpressibleDecl(
                    ob.kind.name() + " -- " + Buckets.reason(ob), src);

            case ABSORBED:
                if (env.isDefined(ob.name))
                {
                    return new LeanAbsorbedDecl(
                        ob.kind.name() + " -- " + Buckets.reason(ob), src);
                }
                
                return new LeanUnsupportedDecl(ob.kind.name()
                    + " -- would be absorbed, but "
                    + (env.isStubbed(ob.name)
                        ? ob.name + " translated only as a stub"
                        : ob.name + " was not emitted")
                    + ", so nothing in the generated file requires the property", src);

            case PROVABLE:
                TCExpression checked = ob.getCheckedExpression();

                if (checked == null)
                {
                    return new LeanUnsupportedDecl(ob.kind.name() + " -- no checked expression", src);
                }

                LeanExprVisitor ev = new LeanExprVisitor();
                LeanExpr statement = checked.apply(ev, null);

                if (!ev.problems.isEmpty())
                {
                    return new LeanUnsupportedDecl(ob.kind.name()
                        + " -- provable, but the statement did not translate: "
                        + ev.problems.get(0).reason(), src);
                }

                return new LeanTheorem(name(ob), statement, "sorry", src);

            default:
                return new LeanUnsupportedDecl(
                    ob.kind.name() + " -- " + Buckets.reason(ob), src);
        }
    }

    private static String name(ProofObligation ob)
    {
        return ("po" + ob.number + "_" + ob.name + "_" + ob.kind.name().toLowerCase())
            .replaceAll("[^A-Za-z0-9_]", "_");
    }

    private ObligationTranslator() {}
}
