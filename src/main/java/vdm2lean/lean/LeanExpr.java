package vdm2lean.lean;

public abstract class LeanExpr extends LeanNode
{
    /** True if this expression needs brackets when it appears as an argument. */
    public boolean compound()
    {
        return false;
    }
}
