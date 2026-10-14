package vdm2lean.ln.expressions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.expressions.TCBinaryExpression;
import com.fujitsu.vdmj.tc.expressions.TCExpression;
import com.fujitsu.vdmj.tc.expressions.TCIntegerLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCLessExpression;
import com.fujitsu.vdmj.tc.expressions.TCVariableExpression;
import com.fujitsu.vdmj.tc.expressions.visitors.TCExpressionVisitor;

import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanIntLit;
import vdm2lean.lean.LeanUnsupportedExpr;
import vdm2lean.lean.LeanVar;
import vdm2lean.lean.Unsupported;


/** TC expression to Lean expression. */
public class LeanExprVisitor extends TCExpressionVisitor<LeanExpr, Object>
{
    public final List<Unsupported> problems = new ArrayList<Unsupported>();
    
    @Override
    public LeanExpr caseLessExpression(TCLessExpression node, Object arg)
    {
        return new LeanBinary("<",
            node.left.apply(this, arg),
            node.right.apply(this, arg));
    }

    @Override
    public LeanExpr caseVariableExpression(TCVariableExpression node, Object arg)
    {
        return new LeanVar(node.name.getName());
    }

    @Override
    public LeanExpr caseIntegerLiteralExpression(TCIntegerLiteralExpression node, Object arg)
    {
        return new LeanIntLit(node.value.value);
    }

    @Override
    public LeanExpr caseBinaryExpression(TCBinaryExpression node, Object arg)
    {
        return unsupported("binary operator " + node.op, node);
    }

    @Override
    public LeanExpr caseExpression(TCExpression node, Object arg)
    {
        return unsupported(node.getClass().getSimpleName(), node);
    }

    private LeanExpr unsupported(String reason, TCExpression node)
    {
        LeanUnsupportedExpr e =
            new LeanUnsupportedExpr(reason, node + "  [" + node.location + "]");

        problems.add(e);
        return e;
    }
}
