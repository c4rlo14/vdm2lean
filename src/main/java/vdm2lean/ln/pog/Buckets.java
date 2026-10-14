package vdm2lean.ln.pog;

import com.fujitsu.vdmj.pog.POType;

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

    public static Bucket classify(POType kind)
    {
        switch (kind)
        {
            case INV_SATISFIABILITY:    return Bucket.PROVABLE;
            case TOTAL_FUNCTION:        return Bucket.INEXPRESSIBLE;
            default:                    return Bucket.OUT_OF_SCOPE;
        }
    }

    public static String reason(POType kind)
    {
        switch (kind)
        {
            case INV_SATISFIABILITY:
                return "asserts that the invariant admits at least one value";

            case TOTAL_FUNCTION:
                return "is_(f(x), bool) asks whether an application is well typed. "
                     + "The generated inv_T is a total function by construction, so the "
                     + "obligation has no content in Lean";

            default:
                return "not yet implemented by this translator";
        }
    }

    private Buckets() {}
}
