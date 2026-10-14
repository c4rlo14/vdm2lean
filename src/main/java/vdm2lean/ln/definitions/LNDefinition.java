package vdm2lean.ln.definitions;

import java.util.List;

import vdm2lean.lean.LeanDecl;
import vdm2lean.ln.LNNode;

/** Base of the LN definition hierarchy */
public abstract class LNDefinition extends LNNode
{
    public abstract List<LeanDecl> toLean();
}