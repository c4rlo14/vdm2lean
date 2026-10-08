package vdm2lean.ln.types;

import com.fujitsu.vdmj.tc.types.TCNaturalType;

import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;

public class LNNatType extends LNType
{
    public final TCNaturalType vdm;
    
    public LNNatType(TCNaturalType vdm)
    {
        this.vdm = vdm;
    }

    @Override
    public LeanType toLean()
    {
        return new LeanTypeConst("Int");
    }

    @Override
    public String toString()
    {
        return "LNNatType";
    }
}
