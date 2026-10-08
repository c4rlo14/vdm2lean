package vdm2lean.ln.types;

import vdm2lean.lean.LeanType;
import vdm2lean.ln.LNNode;

/** Root of the LN type hierarchy */
public abstract class LNType extends LNNode
{
    public LNType() {}
    public abstract LeanType toLean();  
}
