package vdm2lean.ln.definitions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.definitions.TCTypeDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;
import com.fujitsu.vdmj.tc.patterns.TCIdentifierPattern;
import com.fujitsu.vdmj.tc.types.TCField;
import com.fujitsu.vdmj.tc.types.TCNamedType;
import com.fujitsu.vdmj.tc.types.TCQuoteType;
import com.fujitsu.vdmj.tc.types.TCRecordType;
import com.fujitsu.vdmj.tc.types.TCType;
import com.fujitsu.vdmj.tc.types.TCUnionType;

import vdm2lean.lean.LeanAbbrev;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanBinder;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanField;
import vdm2lean.lean.LeanInductive;
import vdm2lean.lean.LeanName;
import vdm2lean.lean.LeanStructure;
import vdm2lean.lean.LeanTrue;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeApp;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.LeanVar;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.types.InvariantSubject;
import vdm2lean.ln.types.LeanInvariantVisitor;
import vdm2lean.ln.types.LeanTypeVisitor;

public class LNTypeDefinition extends LNDefinition
{
    public TCTypeDefinition mappedFrom = null;
    public final TCNameToken name;
    
    public LNTypeDefinition(TCNameToken name)
    {
        this.name = name;
    }

    @Override
    public List<LeanDecl> toLean()
    {
        if (mappedFrom.type instanceof TCNamedType)
        {
            return synonym((TCNamedType)mappedFrom.type);
        }

        if (mappedFrom.type instanceof TCRecordType)
        {
            return record((TCRecordType)mappedFrom.type);
        }

        List<LeanDecl> result = new ArrayList<LeanDecl>();

        result.add(new LeanUnsupportedDecl(
            mappedFrom.type.getClass().getSimpleName() + " type definition", source()));

        return result;
    }

    private boolean isQuoteUnion(TCType type)
    {
        if (type instanceof TCQuoteType)
        {
            return true;
        }

        if (type instanceof TCUnionType)
        {
            for (TCType t: ((TCUnionType)type).types)
            {
                if (!(t instanceof TCQuoteType))
                {
                    return false;
                }
            }

            return true;
        }

        return false;
    }

    private List<LeanDecl> quotes(TCType type)
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();
        String typeName = LeanName.of(name.getName());
        List<String> ctors = new ArrayList<String>();

        if (type instanceof TCQuoteType)
        {
            ctors.add(LeanName.of(((TCQuoteType)type).value));
        }
        else
        {
            for (TCType t: ((TCUnionType)type).types)
            {
                ctors.add(LeanName.of(((TCQuoteType)t).value));
            }
        }

        result.add(new LeanInductive(typeName, ctors, source()));
        emitInvariant(result, typeName, invariantVariable(), new ArrayList<LeanExpr>());

        return result;
    }

    private List<LeanDecl> synonym(TCNamedType named)
    {
        if (isQuoteUnion(named.type))
        {
            return quotes(named.type);
        }

        List<LeanDecl> result = new ArrayList<LeanDecl>();
        String typeName = LeanName.of(name.getName());
        LeanType carrier = named.type.apply(new LeanTypeVisitor(), null);

        if (carrier instanceof Unsupported)
        {
            result.add(new LeanUnsupportedDecl(((Unsupported)carrier).reason(), source()));

            return result;
        }

        result.add(new LeanAbbrev(typeName, carrier, source()));

        String var = invariantVariable();
        List<LeanExpr> induced = new ArrayList<LeanExpr>();
        LeanExpr carrierInv = named.type.apply(new LeanInvariantVisitor(), new InvariantSubject(var));

        if (carrierInv != null)
        {
            induced.add(carrierInv);
        }

        emitInvariant(result, typeName, var, induced);

        return result;
    }

    private boolean mentionsProp(LeanType type)
    {
        if (type instanceof LeanTypeConst)
        {
            return ((LeanTypeConst)type).name.equals("Prop");
        }

        if (type instanceof LeanTypeApp)
        {
            for (LeanType a: ((LeanTypeApp)type).args)
            {
                if(mentionsProp(a))
                {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean hasPropField(List<LeanStructure.Field> fields)
    {
        for (LeanStructure.Field f: fields)
        {
            if (mentionsProp(f.type))
            {
                return true;
            }
        }

        return false;
    }

    private List<LeanDecl> record(TCRecordType rec)
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();
        String typeName = LeanName.of(name.getName());
        String var = invariantVariable();

        List<LeanStructure.Field> fields = new ArrayList<LeanStructure.Field>();
        List<LeanExpr> induced = new ArrayList<LeanExpr>();

        for (TCField field: rec.fields)
        {
            LeanType ftype = field.type.apply(new LeanTypeVisitor(), null);

            if (ftype instanceof Unsupported)
            {
                result.add(new LeanUnsupportedDecl(
                    "field " + field.tag + ": " + ((Unsupported)ftype).reason(), source()));

                return result;
            }

            String fname = LeanName.of(field.tag);
            fields.add(new LeanStructure.Field(fname, ftype));

            LeanExpr fieldInv = field.type.apply(new LeanInvariantVisitor(),
                new InvariantSubject(
                    new LeanField(new LeanVar(var), fname),
                    fname
                ));

            if (fieldInv != null)
            {
                induced.add(fieldInv);
            }
        }

        LeanStructure structure = new LeanStructure(typeName, fields, source());

        if (!hasPropField(fields) && !hasMapField(rec))
        {
            structure.deriving.add("DecidableEq");
        }

        result.add(structure);

        emitInvariant(result, typeName, var, induced);

        return result;
    }

    private boolean hasMapField(TCRecordType rec)
    {
        for (TCField field: rec.fields)
        {
            if (field.type.isMap(field.tagname.getLocation()))
            {
                return true;
            }
        }

        return false;
    }

    private String invariantVariable()
    {
        if (mappedFrom.invExpression != null && mappedFrom.invPattern instanceof TCIdentifierPattern)
        {
            return LeanName.of(((TCIdentifierPattern)mappedFrom.invPattern).name.getName());
        }

        return "t";
    }

    private void emitInvariant(List<LeanDecl> result, String typeName, String var, List<LeanExpr> induced)
    {
        LeanExpr declared = null;

        if (mappedFrom.invExpression != null)
        {
            if (!(mappedFrom.invPattern instanceof TCIdentifierPattern))
            {
                result.add(new LeanUnsupportedDecl(
                    "inv pattern: " + mappedFrom.invPattern.getClass().getSimpleName(), source()));

                return;
            }

            LeanExprVisitor ev = new LeanExprVisitor();
            declared = mappedFrom.invExpression.apply(ev, null);

            if (!ev.problems.isEmpty())
            {
                result.add(new LeanUnsupportedDecl(
                    "inv clause: " + ev.problems.get(0).reason(), source()));

                return;
            }
        }

        List<LeanExpr> conjuncts = new ArrayList<LeanExpr>(induced);

        if (declared != null)
        {
            conjuncts.add(declared);
        }

        LeanExpr body;
        String binder = var;

        if (conjuncts.isEmpty())
        {
            body = new LeanTrue();
            binder = "_" + var;
        }
        else
        {
            body = conjuncts.get(conjuncts.size() - 1);

            for (int i = conjuncts.size() - 2; i >= 0; i--)
            {
                body = new LeanBinary("\u2227", conjuncts.get(i), body);
            }
        }

        LeanDef inv = new LeanDef(
            "inv_" + typeName, new LeanTypeConst("Prop"), body, null);

        inv.attributes.add("vdm");
        inv.params.add(new LeanBinder(binder, new LeanTypeConst(typeName)));
        result.add(inv);

        return;
    }

    private String source()
    {
        return mappedFrom.toString().replace('\n', ' ').trim() + "  [" + mappedFrom.location + "]";
    }

    @Override
    public String toString()
    {
        return "LNTypeDefinition(" + name + " : " + mappedFrom.type + ")";
    }
}
