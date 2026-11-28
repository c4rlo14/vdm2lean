package vdm2lean.ln.definitions;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fujitsu.vdmj.tc.expressions.TCExpression;

import vdm2lean.lean.LeanBinder;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.LeanVar;
import vdm2lean.ln.expressions.LeanExprVisitor;

public class FunctionTranslator
{
    private FunctionTranslator() {}

    private static List<LeanBinder> used(List<LeanBinder> params, LeanExpr body)
    {
        Set<String> refs = new HashSet<String>();
        body.references(refs, new HashSet<String>());

        List<LeanBinder> result = new ArrayList<LeanBinder>();

        for (LeanBinder p: params)
        {
            boolean markable = !refs.contains(p.name) && !p.name.startsWith("\u00ab");

            result.add(markable ? new LeanBinder("_" + p.name, p.type) : p);
        }

        return result;
    }
    
    public static List<LeanDecl> toLean(
        String fname,
        List<LeanBinder> params,
        LeanType resultType,
        String resultBinder,
        TCExpression precondition,
        TCExpression body,
        TCExpression postcondition,
        String source,
        String measureName
    )
    {
        List <LeanDecl> result = new ArrayList<LeanDecl>();

        if (precondition != null)
        {
            LeanExprVisitor visitor = new LeanExprVisitor();
            LeanExpr pre = precondition.apply(visitor, null);

            if (!visitor.problems.isEmpty())
            {
                result.add(new LeanUnsupportedDecl(
                    "pre clause: " + visitor.problems.get(0).reason(), source));
            }
            else
            {
                LeanDef predef = new LeanDef(
                    "pre_" + fname, new LeanTypeConst("Prop"), pre, null);

                predef.attributes.add("vdm");
                predef.params.addAll(used(params, pre));
                result.add(predef);
            }
        }

        if (body == null)
        {
            result.add(new LeanUnsupportedDecl(
                "implicit function " + fname + " has no body", source));
        }
        else
        {
            LeanExprVisitor visitor = new LeanExprVisitor();
            LeanExpr translated = body.apply(visitor, null);

            if (!visitor.problems.isEmpty())
            {
                result.add(new LeanUnsupportedDecl(
                    "body: " + visitor.problems.get(0).reason(), source));

                translated = new LeanVar("sorry");
            }

            LeanDef def = new LeanDef(fname, resultType, translated, source);

            if (measureName != null)
            {
                def.measureName = measureName;
                def.decreasingBy = "first | (simp_all [vdm]; done) | (apply Vdm.len_tl_lt; assumption) | sorry";;
            }

            def.params.addAll(used(params, translated));

            if (visitor.problems.isEmpty())
            {
                if (measureName == null)
                {
                    def.attributes.add("vdm");
                }
            }
            else
            {
                def.faithful = false;
            }

            result.add(def);
        }

        if (postcondition != null)
        {
            LeanExprVisitor visitor = new LeanExprVisitor();
            LeanExpr post = postcondition.apply(visitor, null);

            if (!visitor.problems.isEmpty())
            {
                result.add(new LeanUnsupportedDecl(
                    "post clause: " + visitor.problems.get(0).reason(), source));
            }
            else
            {
                LeanDef postdef = new LeanDef(
                    "post_" + fname, new LeanTypeConst("Prop"), post, null);

                postdef.attributes.add("vdm");
                postdef.params.addAll(used(params, post));
                postdef.params.add(new LeanBinder(resultBinder, resultType));
                result.add(postdef);
            }
        }

        return result;
    }
}
