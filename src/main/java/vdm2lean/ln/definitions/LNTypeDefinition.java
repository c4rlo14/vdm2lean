package vdm2lean.ln.definitions;

import com.fujitsu.vdmj.tc.definitions.TCTypeDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;
import vdm2lean.ln.types.LNInvariantType;

public class LNTypeDefinition extends LNDefinition
{
    public final TCTypeDefinition vdm;
    public final TCNameToken name;
    public final LNInvariantType type;
    
    public LNTypeDefinition(TCTypeDefinition vdm, TCNameToken name, LNInvariantType type)
    {
        this.vdm = vdm;
        this.name = name;
        this.type = type;
    }

    @Override
    public String toString()
    {
        return "LNTypeDefinition(" + name + " : " + type + ")";
    }
}
