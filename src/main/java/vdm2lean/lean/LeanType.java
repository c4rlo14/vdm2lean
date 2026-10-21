package vdm2lean.lean;

public abstract class LeanType extends LeanNode
{
    /** True if this type needs brackets when it appears as a type argument. */
    public boolean compound()
    {
        return false;
    }
}
