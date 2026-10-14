package vdm2lean.ln.definitions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.definitions.TCTypeDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;
import com.fujitsu.vdmj.tc.patterns.TCIdentifierPattern;
import com.fujitsu.vdmj.tc.types.TCNamedType;

import vdm2lean.lean.LeanAbbrev;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanBinder;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanTrue;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.types.LeanInvariantVisitor;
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
    public List<LeanDecl> toLean()
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();

        if (!(vdm.type instanceof TCNamedType))
        {
            result.add(new LeanUnsupportedDecl(
                vdm.type.getClass().getSimpleName() + " type definition", source()));

            return result;
        }

        TCNamedType named = (TCNamedType)vdm.type;
        String typeName = name.toString();
        LeanType body = named.type.apply(new LeanTypeVisitor(), null);

        if (body instanceof Unsupported)
        {
            result.add(new LeanUnsupportedDecl(((Unsupported)body).reason(), source()));
            
            return result;
        }

        result.add(new LeanAbbrev(name.toString(), body, source()));

        String var = "t";
        LeanExpr declared = null;
        boolean invBroken = false;

        if(vdm.invExpression != null)
        {
            if(vdm.invPattern instanceof TCIdentifierPattern)
            {
                var = ((TCIdentifierPattern)vdm.invPattern).name.getName();

                LeanExprVisitor ev = new LeanExprVisitor();
                declared = vdm.invExpression.apply(ev, null);

                if (!ev.problems.isEmpty())
                {
                    result.add(new LeanUnsupportedDecl(
                        "inv clause: " + ev.problems.get(0).reason(), source()));
                    invBroken = true;
                }
            }
            else
            {
                result.add(new LeanUnsupportedDecl(
                    "inv pattern: " + vdm.invPattern.getClass().getSimpleName(), source()));
                invBroken = true;
            }
        }

        if (!invBroken)
        {
            LeanExpr induced = named.type.apply(new LeanInvariantVisitor(), var);
            LeanExpr invBody;

            if (induced == null && declared == null)
            {
                invBody = new LeanTrue();
            }
            else if (declared == null)
            {
                invBody = induced;
            }
            else if (induced == null)
            {
                invBody = declared;
            }
            else
            {
                invBody = new LeanBinary("\u2227", induced, declared);
            }

            LeanDef inv = new LeanDef(
                "inv_" + typeName, new LeanTypeConst("Prop"), invBody, null);

            inv.attributes.add("vdm");
            inv.params.add(new LeanBinder(var, new LeanTypeConst(typeName)));
            result.add(inv);
        }

        return result;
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
