package vdm2lean.ln.definitions;

import com.fujitsu.vdmj.tc.definitions.TCTypeDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;

import vdm2lean.lean.LeanAbbrev;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.Unsupported;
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
    public LeanDecl toLean()
    {
        LeanType body = type.toLean();

        if (body instanceof Unsupported)
        {
            return new LeanUnsupportedDecl(((Unsupported)body).reason(), source());
        }

        return new LeanAbbrev(name.toString(), body, source());
    }

    private String source()
    {
        return vdm.toString().replace('\n', ' ').trim() + "  [" + vdm.location + "]";
    }

    @Override
    public String toString()
    {
        return "LNTypeDefinition(" + name + " : " + type + ")";
    }
}
