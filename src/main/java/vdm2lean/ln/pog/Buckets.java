package vdm2lean.ln.pog;

import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.tc.expressions.TCExpression;
import com.fujitsu.vdmj.tc.expressions.TCForAllExpression;
import com.fujitsu.vdmj.tc.expressions.TCIsExpression;
import com.fujitsu.vdmj.tc.types.TCBooleanType;

/** Which evaluation bucket an obligation kind falls into, and why. */
public final class Buckets
{
    public enum Bucket    
    {
        /** Emitted as a theorem for the prover to discharge. */
        PROVABLE,

        /** True by construction in Lean's type theory; nothing to emit. */
        ABSORBED,

        /** No total logic can state it. */
        INEXPRESSIBLE,

        /** This translator does not do it yet. */
        OUT_OF_SCOPE
    }

    private Buckets() {}

    public static Bucket classify(ProofObligation ob)
    {
        switch (ob.kind)
        {
            case INV_SATISFIABILITY:
            case NON_ZERO:
            case MAP_APPLY:
            case FUNC_APPLY:
            case SUB_TYPE:
            case FUNC_POST_CONDITION:
                return Bucket.PROVABLE;
            
            case NON_EMPTY_SEQ:
            case FUNC_RECURSIVE:
            case CASES_EXHAUSTIVE:
                return Bucket.ABSORBED;
            
            case TOTAL_FUNCTION:
                return totalFunction(ob);

            default:
                return Bucket.OUT_OF_SCOPE;
        }
    }

    private static Bucket totalFunction(ProofObligation ob)
    {
        TCIsExpression assertion = assertion(ob);

        if (assertion == null)
        {
            return Bucket.INEXPRESSIBLE;
        }

        if (assertion.typename == null && assertion.basictype instanceof TCBooleanType)
        {
            return Bucket.INEXPRESSIBLE;
        }

        return Bucket.PROVABLE;
    }

    public static TCIsExpression assertion(ProofObligation ob)
    {
        TCExpression e = ob.getCheckedExpression();

        if (e instanceof TCForAllExpression)
        {
            e = ((TCForAllExpression)e).predicate;
        }

        return (e instanceof TCIsExpression) ? (TCIsExpression)e : null;
    }

    public static String reason(ProofObligation ob)
    {
        switch (classify(ob))
        {
            case INEXPRESSIBLE:
                return assertion(ob) == null
                    ? "shape not recognised; classified inexpressible"
                    : "is_(p(x), bool) asks whether a predicate is "
                        + "defined everywhere. Every Lean function into Prop is total by "
                        + "construction, so the question degenerates";

            case ABSORBED:
                switch (ob.kind)
                {
                    case NON_EMPTY_SEQ:
                        return "no separate theorem is needed: a dependent accessor (hd, index) "
                            + "takes the non-emptiness proof as an argument, and a "
                            + "total one (tl) requires nothing because Vdm.tl is "
                            + "defined on the empty sequence";

                    case FUNC_RECURSIVE:
                        return "absorbed: Lean will not accept the "
                            + "recursive definition without a termination argument, "
                            + "which is the decreasing_by goal";

                    case CASES_EXHAUSTIVE:
                        return "absorbed: match is checked for "
                            + "exhaustiveness by Lean's elaborator";

                    default:
                        return "absorbed";
                }

            case OUT_OF_SCOPE:
                return "a kind the supported subset does not generate";

            default:
                return "provable";
        }
    }
}
