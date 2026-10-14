package vdm2lean.ln.pog;

import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.tc.expressions.TCExpression;

import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanInexpressibleDecl;
import vdm2lean.lean.LeanTheorem;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.ln.expressions.LeanExprVisitor;

public class ObligationTranslator
{
    public static LeanDecl toLean(ProofObligation ob)
    {
        String src = ob.getSource().replace('\n', ' ').trim()
                   + "  [PO " + ob.number + ", " + ob.location + "]";

        switch (Buckets.classify(ob.kind))
        {
            case INEXPRESSIBLE:
                return new LeanInexpressibleDecl(
                    ob.kind.name() + " -- " + Buckets.reason(ob.kind), src);

            case PROVABLE:
                TCExpression checked = ob.getCheckedExpression();

                if (checked == null)
                {
                    return new LeanUnsupportedDecl("no checked expression", src);
                }

                LeanExprVisitor ev = new LeanExprVisitor();
                LeanExpr statement = checked.apply(ev, null);

                if (!ev.problems.isEmpty())
                {
                    return new LeanUnsupportedDecl(ev.problems.get(0).reason(), src);
                }

                return new LeanTheorem(name(ob), statement, "sorry", src);

            default:
                return new LeanUnsupportedDecl(
                    ob.kind.name() + " -- " + Buckets.reason(ob.kind), src);
        }
    }

    private static String name(ProofObligation ob)
    {
        return ("po" + ob.number + "_" + ob.name + "_" + ob.kind.name())
            .replaceAll("[^A-Za-z0-9_]", "_")
            .toLowerCase();
    }

    private ObligationTranslator() {}
}
