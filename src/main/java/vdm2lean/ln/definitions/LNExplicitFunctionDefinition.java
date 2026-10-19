package vdm2lean.ln.definitions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.definitions.TCExplicitFunctionDefinition;
import com.fujitsu.vdmj.tc.lex.TCNameToken;
import com.fujitsu.vdmj.tc.patterns.TCPattern;
import com.fujitsu.vdmj.tc.patterns.TCPatternList;
import com.fujitsu.vdmj.tc.types.TCFunctionType;

import vdm2lean.lean.LeanBinder;
import vdm2lean.lean.LeanDecl;
import vdm2lean.lean.LeanDef;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedDecl;
import vdm2lean.lean.LeanVar;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.expressions.LeanExprVisitor;
import vdm2lean.ln.patterns.LeanPatternVisitor;
import vdm2lean.ln.types.LeanTypeVisitor;

public class LNExplicitFunctionDefinition extends LNDefinition
{
    public final TCExplicitFunctionDefinition vdm;
    public final TCNameToken name;
    
    public LNExplicitFunctionDefinition(TCExplicitFunctionDefinition vdm, TCNameToken name)
    {
        this.vdm = vdm;
        this.name = name;
    }

    @Override
    public List<LeanDecl> toLean()
    {
        List<LeanDecl> result = new ArrayList<LeanDecl>();
        String fname = name.getName();

        if (vdm.isTypeInvariant)
        {
            return result;
        }

        if (vdm.typeParams != null && !vdm.typeParams.isEmpty())
        {
            result.add(new LeanUnsupportedDecl("polymorphic function" + fname, source()));

            return result;
        }

        if (vdm.recursive || vdm.measureExp != null)
        {
            result.add(new LeanUnsupportedDecl("recursive function " + fname, source()));

            return result;
        }

        List<LeanBinder> params = new ArrayList<LeanBinder>();
        TCFunctionType ftype = vdm.type;
        int groups = vdm.paramPatternList.size();

        for (int g = 0; g < groups; g++)
        {
            TCPatternList group = vdm.paramPatternList.get(g);

            if (group.size() != ftype.parameters.size())
            {
                result.add(new LeanUnsupportedDecl(
                    "parameter group " + g + " does not match the function type", source()));

                return result;
            }

            for (int i = 0; i < group.size(); i++)
            {
                TCPattern pattern = group.get(i);
                String binder = pattern.apply(new LeanPatternVisitor(), null);

                if (binder == null)
                {
                    result.add(new LeanUnsupportedDecl(
                        "parameter pattern " + pattern.getClass().getSimpleName()
                            + ": " + pattern, source()));

                    return result;
                }

                LeanType ptype = ftype.parameters.get(i).apply(new LeanTypeVisitor(), null);

                if (ptype instanceof Unsupported)
                {
                    result.add(new LeanUnsupportedDecl(
                        "parameter " + binder + ": " + ((Unsupported)ptype).reason(), source()));

                    return result;
                }

                params.add(new LeanBinder(binder, ptype));
            }

            if (g + 1 < groups)
            {
                if (!(ftype.result instanceof TCFunctionType))
                {
                    result.add(new LeanUnsupportedDecl(
                        "curried type is shallower than the parameter list", source()));

                    return result;
                }

                ftype = (TCFunctionType)ftype.result;
            }
        }

        LeanType resultType = ftype.result.apply(new LeanTypeVisitor(), null);

        if (resultType instanceof Unsupported)
        {
            result.add(new LeanUnsupportedDecl(
                "result type: " + ((Unsupported)resultType).reason(), source()));

            return result;
        }

        if (vdm.precondition != null)
        {
            LeanExprVisitor preVisitor = new LeanExprVisitor();
            LeanExpr pre = vdm.precondition.apply(preVisitor, null);

            if (!preVisitor.problems.isEmpty())
            {
                result.add(new LeanUnsupportedDecl(
                    "pre clause: " + preVisitor.problems.get(0).reason(), source()));
            }
            else
            {
                LeanDef predef = new LeanDef(
                    "pre_" + fname, new LeanTypeConst("Prop"), pre, null);

                predef.attributes.add("vdm");
                predef.params.addAll(params);
                result.add(predef);
            }
        }

        LeanExprVisitor bodyVisitor = new LeanExprVisitor();
        LeanExpr body = vdm.body.apply(bodyVisitor, null);

        if (!bodyVisitor.problems.isEmpty())
        {
            result.add(new LeanUnsupportedDecl(
                "body: " + bodyVisitor.problems.get(0).reason(), source()));

            body = new LeanVar("sorry");
        }

        LeanDef def = new LeanDef(fname, resultType, body, source());
        def.params.addAll(params);

        if (bodyVisitor.problems.isEmpty())
        {
            def.attributes.add("vdm");
        }

        result.add(def);

        if (vdm.postcondition != null)
        {
            LeanExprVisitor postVisitor = new LeanExprVisitor();
            LeanExpr post = vdm.postcondition.apply(postVisitor, null);

            if (!postVisitor.problems.isEmpty())
            {
                result.add(new LeanUnsupportedDecl(
                    "post clause: " + postVisitor.problems.get(0).reason(), source()));
            }
            else
            {
                LeanDef postdef = new LeanDef(
                    "post_" + fname, new LeanTypeConst("Prop"), post, null);

                postdef.attributes.add("vdm");
                postdef.params.addAll(params);
                postdef.params.add(new LeanBinder("RESULT", resultType));
                result.add(postdef);
            }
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
        return "LNExplicitFunctionDefinition(" + name + " : " + vdm.type + ")";
    }
}
