package vdm2lean.ln.types;

import com.fujitsu.vdmj.tc.lex.TCNameToken;
import com.fujitsu.vdmj.tc.types.TCNamedType;

import vdm2lean.lean.LeanType;

public class LNNamedType extends LNInvariantType
{
    public final TCNamedType vdm;
    public final TCNameToken typename;
    public final LNType type;
    
    public LNNamedType(TCNamedType vdm, TCNameToken typename, LNType type)
    {
        this.vdm = vdm;
        this.typename = typename;
        this.type = type;
    }

    @Override
    public LeanType toLean()
    {
        return type.toLean();
    }

    @Override
    public String toString()
    {
        return "LNNamedType(" + typename + " = " + type + ")";
    }
}
