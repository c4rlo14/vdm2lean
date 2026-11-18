package vdm2lean.ln.pog;

import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.tc.expressions.TCExpression;

import vdm2lean.lean.LeanAbsorbedDecl;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanBoundedQuantifier;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanInexpressibleDecl;
import vdm2lean.lean.LeanQuantifier;
import vdm2lean.lean.LeanTheorem;
import vdm2lean.lean.LeanTrue;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.passes.Environment;

public class ObligationTranslator
{
    private static final String PROOF =
        "try (first\n"
            + " | (intros; simp_all only [vdm]; done)\n"
            + " | (intros; try simp_all only [vdm]; omega)\n"
            + " | (intros; try simp_all only [vdm]; linarith))\n"
      + "all_goals sorry";
    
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
                String owner = owner(ob);

                if (env.isDefined(owner))
                {
                    return new LeanAbsorbedDecl(
                        ob.kind.name() + " -- " + Buckets.reason(ob), src);
                }
                
                return new LeanUnsupportedDecl(ob.kind.name()
                    + " -- would be absorbed, but "
                    + (env.isStubbed(owner)
                        ? owner + " translated only as a stub"
                        : owner + " was not emitted")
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

                if (vacuous(statement))
                {
                    return new LeanAbsorbedDecl(ob.kind.name()
                        + " -- absorbed by the carrier: the statement degenerates to "
                        + "True, because the type the translation gives the expression "
                        + "already guarantees the property", src);
                }

                return new LeanTheorem(name(ob), statement, PROOF, src);

            default:
                return new LeanUnsupportedDecl(
                    ob.kind.name() + " -- " + Buckets.reason(ob), src);
        }
    }

    public static String owner(ProofObligation ob)
    {
        String[] parts = String.valueOf(ob.name).split(";");

        return parts[parts.length - 1].trim();
    }

    private static String name(ProofObligation ob)
    {
        return ("po" + ob.number + "_" + owner(ob) + "_" + ob.kind.name().toLowerCase())
            .replaceAll("[^A-Za-z0-9_]", "_");
    }

    private static boolean vacuous(LeanExpr e)
    {
        if (e instanceof LeanTrue)
        {
            return true;
        }

        if (e instanceof LeanQuantifier)
        {
            LeanQuantifier q = (LeanQuantifier)e;

            return q.kind.equals("\u2200") && vacuous(q.body);
        }

        if (e instanceof LeanBoundedQuantifier)
        {
            LeanBoundedQuantifier q = (LeanBoundedQuantifier)e;

            return q.symbol.equals("\u2200") && vacuous(q.body);
        }

        if (e instanceof LeanBinary)
        {
            LeanBinary b = (LeanBinary)e;

            return b.op.equals("\u2192") && vacuous(b.right);
        }

        return false;
    }

    private ObligationTranslator() {}
}
