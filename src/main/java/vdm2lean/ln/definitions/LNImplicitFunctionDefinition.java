package vdm2lean.ln.definitions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.definitions.TCImplicitFunctionDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;
import com.fujitsu.vdmj.tc.patterns.TCPattern;
import com.fujitsu.vdmj.tc.types.TCPatternListTypePair;

import vdm2lean.lean.LeanBinder;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.patterns.LeanPatternVisitor;
import vdm2lean.ln.types.LeanTypeVisitor;

/**
 * Implicit and extended explicit functions. The two are one class in VDMJ,
 * distinguished by whether the body is null, and both name their result.
 * LNImplicitFunctionDefinition
 */
public class LNImplicitFunctionDefinition extends LNDefinition
{
    public TCImplicitFunctionDefinition mappedFrom = null;
    public final TCNameToken name;
    
    public LNImplicitFunctionDefinition(TCNameToken name)
    {
        this.name = name;
    }

    private List<LeanDecl> measure(String fname, List<LeanBinder> params)
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();

        LeanType mtype = mappedFrom.measureExp.getType().apply(new LeanTypeVisitor(), null);

        if (!(mtype instanceof LeanTypeConst)
            || !((LeanTypeConst)mtype).name.equals("Int"))
        {
            result.add(new LeanUnsupportedDecl(
                "measure of " + fname + "is not a single insteger", source()));

            return result;
        }

        LeanExprVisitor ev = new LeanExprVisitor();
        LeanExpr body = mappedFrom.measureExp.apply(ev, null);

        if (!ev.problems.isEmpty())
        {
            result.add(new LeanUnsupportedDecl(
                "measure of " + fname + ": " + ev.problems.get(0).reason(), source()));

            return result;
        }

        LeanDef def = new LeanDef("measure_" + fname, mtype, body, null);
        def.attributes.add("vdm");
        def.params.addAll(params);
        result.add(def);

        return result;
    }

    @Override
    public List<LeanDecl> toLean()
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();
        String fname = name.getName();

        if (mappedFrom.typeParams != null && !mappedFrom.typeParams.isEmpty())
        {
            result.add(new LeanUnsupportedDecl("polymorphic function " + fname, source()));

            return result;
        }

        List<LeanBinder> params = new ArrayList<LeanBinder>();

        for (TCPatternListTypePair pair: mappedFrom.parameterPatterns)
        {
            LeanType ptype = pair.type.apply(new LeanTypeVisitor(), null);

            if (ptype instanceof Unsupported)
            {
                result.add(new LeanUnsupportedDecl(
                    "parameter type: " + ((Unsupported)ptype).reason(), source()));

                return result;
            }

            for (TCPattern pattern: pair.patterns)
            {
                String binder = pattern.apply(new LeanPatternVisitor(), null);

                if (binder == null)
                {
                    result.add(new LeanUnsupportedDecl(
                        "parameter pattern " + pattern.getClass().getSimpleName()
                            + ": " + pattern, source()));

                    return result;
                }

                params.add(new LeanBinder(binder, ptype));
            }
        }

        LeanType resultType = mappedFrom.result.type.apply(new LeanTypeVisitor(), null);

        if (resultType instanceof Unsupported)
        {
            result.add(new LeanUnsupportedDecl(
                "result type: " + ((Unsupported)resultType).reason(), source()));

            return result;
        }

        String resultBinder = mappedFrom.result.pattern.apply(new LeanPatternVisitor(), null);

        if (resultBinder == null)
        {
            result.add(new LeanUnsupportedDecl(
                "result patter " + mappedFrom.result.pattern.getClass().getSimpleName(), source()));

            return result;
        }

        if (mappedFrom.measureExp != null)
        {
            result.addAll(measure(fname, params));
        }

        if (mappedFrom.recursive && mappedFrom.measureExp == null)
        {
            result.add(new LeanUnsupportedDecl(
                "recursive function without a measure: " + fname, source()));
        }

        result.addAll(FunctionTranslator.toLean(
            fname,
            params,
            resultType,
            resultBinder,
            mappedFrom.precondition,
            mappedFrom.body,
            mappedFrom.postcondition,
            source(),
            mappedFrom.measureExp != null ? "measure_" + fname : null));

        return result;
    }

    private String source()
    {
        return mappedFrom.toString().replace('\n', ' ').trim() + "  [" + mappedFrom.location + "]";
    }

    @Override
    public String toString()
    {
        return "LNImplicitFunctionDefinition(" + name + " : " + mappedFrom.type + ")";
    }
}
