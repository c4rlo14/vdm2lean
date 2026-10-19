package vdm2lean.ln.expressions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.expressions.TCAndExpression;
import com.fujitsu.vdmj.tc.expressions.TCBinaryExpression;
import com.fujitsu.vdmj.tc.expressions.TCDivideExpression;
import com.fujitsu.vdmj.tc.expressions.TCExistsExpression;
import com.fujitsu.vdmj.tc.expressions.TCExpression;
import com.fujitsu.vdmj.tc.expressions.TCGreaterExpression;
import com.fujitsu.vdmj.tc.expressions.TCIntegerLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCLessExpression;
import com.fujitsu.vdmj.tc.expressions.TCRealLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCVariableExpression;
import com.fujitsu.vdmj.tc.expressions.visitors.TCExpressionVisitor;
import com.fujitsu.vdmj.tc.patterns.TCIdentifierPattern;
import com.fujitsu.vdmj.tc.patterns.TCMultipleTypeBind;
import com.fujitsu.vdmj.tc.types.TCType;

import vdm2lean.lean.LeanAscribe;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanIntLit;
import vdm2lean.lean.LeanQuantifier;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedExpr;
import vdm2lean.lean.LeanVar;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.types.LeanInvariantVisitor;
import vdm2lean.ln.types.LeanTypeVisitor;


/** TC expression to Lean expression. */
public class LeanExprVisitor extends TCExpressionVisitor<LeanExpr, Object>
{
    public final List<Unsupported> problems = new ArrayList<Unsupported>();
    
    /**
     * The node's own type is bool, which is not a numeric carrier,
     * so the operands are brought to the wider of the two.
     */
    private LeanExpr relational(String op, TCBinaryExpression node, Object arg)
    {
        return numeric(op, node.left, node.right,
            wider(node.left.getType(), node.right.getType()), arg
        );
    }

    /**
     * Emit a binary operator whose operands must both sit on the carrier of target,
     * inserting an ascription where an operand does not already sit there.
     */
    private LeanExpr numeric(String op, TCExpression left, TCExpression right, TCType target, Object arg)
    {
        boolean wantRat = isRational(target);
        boolean leftRat = isRational(left.getType());
        boolean rightRat = isRational(right.getType());

        boolean fixed = (wantRat == leftRat && !isLiteral(left))
                     || (wantRat == rightRat && !isLiteral(right));

        return new LeanBinary(op,
            operand(left, wantRat, leftRat, fixed, arg),
            operand(right, wantRat, rightRat, fixed, arg)
        );
    }

    private LeanExpr operand(TCExpression e, boolean wantRat, boolean isRat, boolean fixed, Object arg)
    {
        LeanExpr lean = e.apply(this, arg);

        if (wantRat == isRat || (isLiteral(e) && fixed))
        {
            return lean;
        }

        return new LeanAscribe(lean, new LeanTypeConst(wantRat ? "Rat" : "Int"));
    }

    private boolean isRational(TCType type)
    {
        return type.isNumeric(type.location) && !type.getNumeric().isWhole();
    }

    private TCType wider(TCType a, TCType b)
    {
        if (!a.isNumeric(a.location) || !b.isNumeric(b.location))
        {
            return a;
        }

        return a.getNumeric().getWeight() >= b.getNumeric().getWeight() ? a : b;
    }

    private boolean isLiteral(TCExpression e)
    {
        return e instanceof TCIntegerLiteralExpression
            || e instanceof TCRealLiteralExpression;
    }

    @Override
    public LeanExpr caseAndExpression(TCAndExpression node, Object arg)
    {
        return new LeanBinary("\u2227",
            node.left.apply(this, arg),
            node.right.apply(this, arg)
        );
    }

    @Override
    public LeanExpr caseLessExpression(TCLessExpression node, Object arg)
    {
        return relational("<", node, arg);
    }

    @Override
    public LeanExpr caseGreaterExpression(TCGreaterExpression node, Object arg)
    {
        return relational(">", node, arg);
    }

    @Override
    public LeanExpr caseDivideExpression(TCDivideExpression node, Object arg)
    {
        return numeric("/", node.left, node.right, node.getType(), arg);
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
    public LeanExpr caseExistsExpression(TCExistsExpression node, Object arg)
    {
        if (node.bindList.size() != 1 || !(node.bindList.get(0) instanceof TCMultipleTypeBind))
        {
            return unsupported("exists over " + node.bindList.size() + " bind(s)", node);
        }

        TCMultipleTypeBind bind = (TCMultipleTypeBind)node.bindList.get(0);

        if (bind.plist.size() != 1 || !(bind.plist.get(0) instanceof TCIdentifierPattern))
        {
            return unsupported("exists bind pattern", node);
        }

        String var = ((TCIdentifierPattern)bind.plist.get(0)).name.getName();
        LeanType carrier = bind.type.apply(new LeanTypeVisitor(), null);
        LeanExpr guard = bind.type.apply(new LeanInvariantVisitor(), var);
        LeanExpr pred = node.predicate.apply(this, arg);

        LeanExpr body = guard == null
            ? pred
            : new LeanBinary("\u2227", guard, pred);

        return new LeanQuantifier("\u2203", var, carrier, body);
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
