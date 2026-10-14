package vdm2lean.ln.definitions;

import com.fujitsu.vdmj.tc.definitions.TCTypeDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;
import com.fujitsu.vdmj.tc.types.TCNamedType;

import vdm2lean.lean.LeanAbbrev;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.types.LeanTypeVisitor;

public class LNTypeDefinition extends LNDefinition
{
    public final TCTypeDefinition vdm;
    public final TCNameToken name;
    
    public LNTypeDefinition(TCTypeDefinition vdm, TCNameToken name)
    {
        this.vdm = vdm;
        this.name = name;
    }

    @Override
    public LeanDecl toLean()
    {
        if (!(vdm.type instanceof TCNamedType))
        {
            return new LeanUnsupportedDecl(
                vdm.type.getClass().getSimpleName() + " type definition", source());
        }

        TCNamedType named = (TCNamedType)vdm.type;
        LeanType body = named.type.apply(new LeanTypeVisitor(), null);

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
        return "LNTypeDefinition(" + name + " : " + vdm.type + ")";
    }
}
