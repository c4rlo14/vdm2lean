package vdm2lean.lean;

public abstract class LeanDecl extends LeanNode
{
    /** The name this declaration introduces, or null */
    public abstract String declaredName();

    /** The VDM source this declaration came from. */
    public abstract String source();
}
