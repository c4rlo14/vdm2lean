package vdm2lean.ln.types;

import com.fujitsu.vdmj.tc.types.TCNaturalType;

public class LNNatType extends LNType
{
    public final TCNaturalType vdm;
    
    public LNNatType(TCNaturalType vdm)
    {
        this.vdm = vdm;
    }

    @Override
    public String toString()
    {
        return "LNNatType";
    }
}
