package vdm2lean.ln.expressions;

import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.tc.definitions.TCDefinition;
import com.fujitsu.vdmj.tc.definitions.TCValueDefinition;
import com.fujitsu.vdmj.tc.expressions.TCAbsoluteExpression;
import com.fujitsu.vdmj.tc.expressions.TCAndExpression;
import com.fujitsu.vdmj.tc.expressions.TCApplyExpression;
import com.fujitsu.vdmj.tc.expressions.TCBinaryExpression;
import com.fujitsu.vdmj.tc.expressions.TCBooleanLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCCardinalityExpression;
import com.fujitsu.vdmj.tc.expressions.TCCaseAlternative;
import com.fujitsu.vdmj.tc.expressions.TCCasesExpression;
import com.fujitsu.vdmj.tc.expressions.TCCharLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCDistConcatExpression;
import com.fujitsu.vdmj.tc.expressions.TCDistUnionExpression;
import com.fujitsu.vdmj.tc.expressions.TCDivExpression;
import com.fujitsu.vdmj.tc.expressions.TCDivideExpression;
import com.fujitsu.vdmj.tc.expressions.TCElementsExpression;
import com.fujitsu.vdmj.tc.expressions.TCElseIfExpression;
import com.fujitsu.vdmj.tc.expressions.TCEqualsExpression;
import com.fujitsu.vdmj.tc.expressions.TCEquivalentExpression;
import com.fujitsu.vdmj.tc.expressions.TCExists1Expression;
import com.fujitsu.vdmj.tc.expressions.TCExistsExpression;
import com.fujitsu.vdmj.tc.expressions.TCExpression;
import com.fujitsu.vdmj.tc.expressions.TCFieldExpression;
import com.fujitsu.vdmj.tc.expressions.TCFloorExpression;
import com.fujitsu.vdmj.tc.expressions.TCForAllExpression;
import com.fujitsu.vdmj.tc.expressions.TCGreaterEqualExpression;
import com.fujitsu.vdmj.tc.expressions.TCGreaterExpression;
import com.fujitsu.vdmj.tc.expressions.TCHeadExpression;
import com.fujitsu.vdmj.tc.expressions.TCIfExpression;
import com.fujitsu.vdmj.tc.expressions.TCImpliesExpression;
import com.fujitsu.vdmj.tc.expressions.TCInSetExpression;
import com.fujitsu.vdmj.tc.expressions.TCIndicesExpression;
import com.fujitsu.vdmj.tc.expressions.TCIntegerLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCIsExpression;
import com.fujitsu.vdmj.tc.expressions.TCLenExpression;
import com.fujitsu.vdmj.tc.expressions.TCLessEqualExpression;
import com.fujitsu.vdmj.tc.expressions.TCLessExpression;
import com.fujitsu.vdmj.tc.expressions.TCLetDefExpression;
import com.fujitsu.vdmj.tc.expressions.TCMapDomainExpression;
import com.fujitsu.vdmj.tc.expressions.TCMapRangeExpression;
import com.fujitsu.vdmj.tc.expressions.TCMkTypeExpression;
import com.fujitsu.vdmj.tc.expressions.TCModExpression;
import com.fujitsu.vdmj.tc.expressions.TCMuExpression;
import com.fujitsu.vdmj.tc.expressions.TCNilExpression;
import com.fujitsu.vdmj.tc.expressions.TCNotEqualExpression;
import com.fujitsu.vdmj.tc.expressions.TCNotExpression;
import com.fujitsu.vdmj.tc.expressions.TCNotInSetExpression;
import com.fujitsu.vdmj.tc.expressions.TCOrExpression;
import com.fujitsu.vdmj.tc.expressions.TCPlusExpression;
import com.fujitsu.vdmj.tc.expressions.TCPowerSetExpression;
import com.fujitsu.vdmj.tc.expressions.TCProperSubsetExpression;
import com.fujitsu.vdmj.tc.expressions.TCQuoteLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCRealLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCRecordModifier;
import com.fujitsu.vdmj.tc.expressions.TCRemExpression;
import com.fujitsu.vdmj.tc.expressions.TCReverseExpression;
import com.fujitsu.vdmj.tc.expressions.TCSeqConcatExpression;
import com.fujitsu.vdmj.tc.expressions.TCSeqEnumExpression;
import com.fujitsu.vdmj.tc.expressions.TCSetCompExpression;
import com.fujitsu.vdmj.tc.expressions.TCSetDifferenceExpression;
import com.fujitsu.vdmj.tc.expressions.TCSetEnumExpression;
import com.fujitsu.vdmj.tc.expressions.TCSetIntersectExpression;
import com.fujitsu.vdmj.tc.expressions.TCSetRangeExpression;
import com.fujitsu.vdmj.tc.expressions.TCSetUnionExpression;
import com.fujitsu.vdmj.tc.expressions.TCStringLiteralExpression;
import com.fujitsu.vdmj.tc.expressions.TCSubsetExpression;
import com.fujitsu.vdmj.tc.expressions.TCSubtractExpression;
import com.fujitsu.vdmj.tc.expressions.TCTailExpression;
import com.fujitsu.vdmj.tc.expressions.TCTimesExpression;
import com.fujitsu.vdmj.tc.expressions.TCUnaryExpression;
import com.fujitsu.vdmj.tc.expressions.TCUnaryMinusExpression;
import com.fujitsu.vdmj.tc.expressions.TCUnaryPlusExpression;
import com.fujitsu.vdmj.tc.expressions.TCVariableExpression;
import com.fujitsu.vdmj.tc.expressions.visitors.TCExpressionVisitor;
import com.fujitsu.vdmj.tc.patterns.TCMultipleBind;
import com.fujitsu.vdmj.tc.patterns.TCMultipleBindList;
import com.fujitsu.vdmj.tc.patterns.TCMultipleSeqBind;
import com.fujitsu.vdmj.tc.patterns.TCMultipleSetBind;
import com.fujitsu.vdmj.tc.patterns.TCMultipleTypeBind;
import com.fujitsu.vdmj.tc.patterns.TCPattern;
import com.fujitsu.vdmj.tc.patterns.TCSeqBind;
import com.fujitsu.vdmj.tc.patterns.TCSetBind;
import com.fujitsu.vdmj.tc.patterns.TCTypeBind;
import com.fujitsu.vdmj.tc.types.TCType;

import vdm2lean.lean.LeanAnon;
import vdm2lean.lean.LeanApp;
import vdm2lean.lean.LeanAscribe;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanBoundedQuantifier;
import vdm2lean.lean.LeanCharLit;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanFalse;
import vdm2lean.lean.LeanField;
import vdm2lean.lean.LeanIf;
import vdm2lean.lean.LeanIntLit;
import vdm2lean.lean.LeanLambda;
import vdm2lean.lean.LeanLet;
import vdm2lean.lean.LeanMatch;
import vdm2lean.lean.LeanName;
import vdm2lean.lean.LeanQuantifier;
import vdm2lean.lean.LeanQuote;
import vdm2lean.lean.LeanRatLit;
import vdm2lean.lean.LeanSeqLit;
import vdm2lean.lean.LeanSetLit;
import vdm2lean.lean.LeanTrue;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnary;
import vdm2lean.lean.LeanUnique;
import vdm2lean.lean.LeanUnsupportedExpr;
import vdm2lean.lean.LeanVar;
import vdm2lean.lean.LeanWith;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.patterns.LeanPatternVisitor;
import vdm2lean.ln.types.InvariantSubject;
import vdm2lean.ln.types.LeanInvariantVisitor;
import vdm2lean.ln.types.LeanTypeVisitor;


/** TC expression to Lean expression. */
public class LeanExprVisitor extends TCExpressionVisitor<LeanExpr, Object>
{
    public final List<Unsupported> problems = new ArrayList<Unsupported>();
    private int hypotheses = 0;

    private String freshHypothesis()
    {
        return "h" + (++hypotheses);
    }

    private Facts facts(Object arg)
    {
        return (arg instanceof Facts) ? (Facts)arg : Facts.NONE;
    }    
    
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

        LeanType to = new LeanTypeConst(wantRat ? "Rat" : "Int");

        if (!isAtomic(e))
        {
            LeanType from = new LeanTypeConst(wantRat ? "Int" : "Rat");

            return new LeanAscribe(new LeanAscribe(lean, from), to);
        }

        return new LeanAscribe(lean, to);
    }

    private boolean isAtomic(TCExpression e)
    {
        return isLiteral(e)
            || e instanceof TCVariableExpression
            || e instanceof TCFieldExpression;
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
        if (e instanceof TCUnaryMinusExpression)
        {
            return isLiteral(((TCUnaryMinusExpression)e).exp);
        }

        if (e instanceof TCUnaryPlusExpression)
        {
            return isLiteral(((TCUnaryPlusExpression)e).exp);
        }

        return e instanceof TCIntegerLiteralExpression
            || e instanceof TCRealLiteralExpression;
    }

    private LeanExpr equality(boolean negated, TCBinaryExpression node, Object arg)
    {
        if (isProp(node.left.getType()) || isProp(node.right.getType()))
        {
            LeanExpr iff = new LeanBinary("\u2194", 
                node.left.apply(this, arg),
                node.right.apply(this, arg));

            return negated ? new LeanUnary("\u00ac", iff) : iff;
        }

        return numeric(negated ? "\u2260" : "=", node.left, node.right, wider(node.left.getType(), node.right.getType()), arg);
    }

    private boolean isProp(TCType type)
    {
        return "Prop".equals(type.apply(new LeanTypeVisitor(), null).toString());
    }

    private LeanExpr quantified(String symbol, String combinator, TCMultipleBindList bindList, TCExpression predicate, TCExpression node, Object arg)
    {
        LeanExpr body = predicate.apply(this, arg);

        for (int b = bindList.size() - 1; b >= 0; b--)
        {
            TCMultipleBind bind = bindList.get(b);

            for (int p = bind.plist.size() - 1; p >= 0; p--)
            {
                TCPattern pattern = bind.plist.get(p);
                String var = pattern.apply(new LeanPatternVisitor(), null);

                if (var == null)
                {
                    return unsupported("bind pattern "
                        + pattern.getClass().getSimpleName(), node);
                }

                body = quantifyOne(symbol, combinator, var, bind, body, node, arg);

                if (body instanceof Unsupported)
                {
                    return body;
                }
            }
        }

        return body;
    }

    private LeanExpr quantifyOne(String symbol, String combinator, String var, TCMultipleBind bind, LeanExpr body, TCExpression node, Object arg)
    {
        if (bind instanceof TCMultipleTypeBind)
        {
            TCMultipleTypeBind typeBind = (TCMultipleTypeBind)bind;
            LeanType carrier = typeBind.type.apply(new LeanTypeVisitor(), null);

            if (carrier instanceof Unsupported)
            {
                return unsupported("bind carrier: "
                    + ((Unsupported)carrier).reason(), node);
            }

            LeanExpr guard = typeBind.type.apply(new LeanInvariantVisitor(), new InvariantSubject(var));

            return new LeanQuantifier(symbol, var, carrier, guard == null ? body : new LeanBinary(combinator, guard, body));
        }

        if (bind instanceof TCMultipleSetBind)
        {
            return new LeanBoundedQuantifier(symbol, var, ((TCMultipleSetBind)bind).set.apply(this, arg), body);
        }

        if (bind instanceof TCMultipleSeqBind)
        {
            return new LeanBoundedQuantifier(symbol, var, 
                ((TCMultipleSeqBind)bind).sequence.apply(this, arg), body);
        }

        return unsupported("bind: " + bind.getClass().getSimpleName(), node);
    }

    private LeanExpr mapApply(TCApplyExpression node, Object arg)
    {
        if (node.args.size() != 1)
        {
            return unsupported("map applied to " + node.args.size()
                + " arguments", node);
        }

        LeanExpr map = node.root.apply(this, arg);
        LeanExpr key = node.args.get(0).apply(this, arg);

        return new LeanApp(new LeanField(map, "get"), key);
    }

    private LeanExpr functionApply(TCApplyExpression node, Object arg)
    {
        LeanExpr fn = node.root.apply(this, arg);
        List<LeanExpr> args = new ArrayList<LeanExpr>();

        for (TCExpression a: node.args)
        {
            args.add(a.apply(this, arg));
        }

        if (fn instanceof LeanApp)
        {
            LeanApp head = (LeanApp)fn;
            List<LeanExpr> all = new ArrayList<LeanExpr>(head.args);
            all.addAll(args);

            return new LeanApp(head.fn, all.toArray(new LeanExpr[0]));
        }

        return new LeanApp(fn, args.toArray(new LeanExpr[0]));
    }

    private LeanExpr intBinary(String fn, TCBinaryExpression node, Object arg)
    {
        return new LeanApp(fn, node.left.apply(this, arg), node.right.apply(this, arg));
    }

    private LeanExpr plainBinary(String op, TCBinaryExpression node, Object arg)
    {
        return new LeanBinary(op, node.left.apply(this, arg), node.right.apply(this, arg));
    }

    private boolean mismatched(TCType expected, TCExpression branch)
    {
        LeanType a = expected.apply(new LeanTypeVisitor(), null);
        LeanType b = branch.getType().apply(new LeanTypeVisitor(), null);

        if (a instanceof Unsupported || b instanceof Unsupported)
        {
            return false;
        }

        return !a.toString().equals(b.toString());
    }

    private Facts.Kind elseKind(TCExpression test)
    {
        if (!(test instanceof TCEqualsExpression))
        {
            return null;
        }

        return emptinessKind(((TCEqualsExpression)test).right);
    }

    private Facts.Kind thenKind(TCExpression test)
    {
        if (!(test instanceof TCNotEqualExpression))
        {
            return null;
        }

        return emptinessKind(((TCNotEqualExpression)test).right);
    }

    private Facts.Kind emptinessKind(TCExpression right)
    {
        if (right instanceof TCSeqEnumExpression
            && ((TCSeqEnumExpression)right).members.isEmpty())
        {
            return Facts.Kind.NON_EMPTY;
        }

        if (right instanceof TCNilExpression)
        {
            return Facts.Kind.PRESENT;
        }

        return null;
    }

    private TCExpression subjectOf(TCExpression test)
    {
        return (test instanceof TCEqualsExpression)
            ? ((TCEqualsExpression)test).left
            : ((TCNotEqualExpression)test).left;
    }

    private LeanExpr branch(TCExpression branch, TCType expected, Facts known, TCExpression node)
    {
        if (sameCarrier(expected, branch))
        {
            return branch.apply(this, known);
        }

        String h = known.find(Facts.Kind.PRESENT, branch);

        if (h != null)
        {
            return new LeanApp("Vdm.the", branch.apply(this, known), new LeanVar(h));
        }
        
        if (polymorphicLiteral(branch))
        {
            return branch.apply(this, known);
        }

        TCType actual = branch.getType();

        if (mismatched(expected, branch)
            && expected.isNumeric(node.location) && actual.isNumeric(node.location))
        {
            return operand(branch, isRational(expected), isRational(actual), false, known);
        }

        if (mismatched(expected, branch))
        {
            return unsupported("a branch has carrier "
                + actual.apply(new LeanTypeVisitor(), null)
                + " where the conditional has "
                + expected.apply(new LeanTypeVisitor(), null)
                + ", and no test in scope narrows it", node);  
        }

        return branch.apply(this, known);
    }

    private boolean polymorphicLiteral(TCExpression e)
    {
        if (isLiteral(e))
        {
            return true;
        }

        if (e instanceof TCSeqEnumExpression)
        {
            return ((TCSeqEnumExpression)e).members.isEmpty();
        }

        if (e instanceof TCSetEnumExpression)
        {
            return ((TCSetEnumExpression)e).members.isEmpty();
        }

        return false;
    }

    private boolean sameCarrier(TCType expected, TCExpression branch)
    {
        LeanType a = expected.apply(new LeanTypeVisitor(), null);
        LeanType b = branch.getType().apply(new LeanTypeVisitor(), null);

        if (a instanceof Unsupported || b instanceof Unsupported)
        {
            return false;
        }

        return a.toString().equals(b.toString());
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
    public LeanExpr caseOrExpression(TCOrExpression node, Object arg)
    {
        return new LeanBinary("\u2228", node.left.apply(this, arg), node.right.apply(this, arg));
    }

    @Override
    public LeanExpr caseImpliesExpression(TCImpliesExpression node, Object arg)
    {
        return new LeanBinary("\u2192", node.left.apply(this, arg), node.right.apply(this, arg));
    }

    @Override
    public LeanExpr caseEquivalentExpression(TCEquivalentExpression node, Object arg)
    {
        return new LeanBinary("\u2194", node.left.apply(this, arg), node.right.apply(this, arg));
    }

    @Override
    public LeanExpr caseNotExpression(TCNotExpression node, Object arg)
    {
        return new LeanUnary("\00ac", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseUnaryMinusExpression(TCUnaryMinusExpression node, Object arg)
    {
        if (node.exp instanceof TCIntegerLiteralExpression)
        {
            return new LeanIntLit(-((TCIntegerLiteralExpression)node.exp).value.value);
        }

        return new LeanUnary("-", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseUnaryPlusExpression(TCUnaryPlusExpression node, Object arg)
    {
        return node.exp.apply(this, arg);
    }

    @Override
    public LeanExpr caseUnaryExpression(TCUnaryExpression node, Object arg)
    {
        return unsupported("unary operator " + node.getClass().getSimpleName(), node);
    }

    @Override
    public LeanExpr caseEqualsExpression(TCEqualsExpression node, Object arg)
    {
        return equality(false, node, arg);
    }

    @Override
    public LeanExpr caseNotEqualExpression(TCNotEqualExpression node, Object arg)
    {
        return equality(true, node, arg);
    }

    @Override
    public LeanExpr caseLessExpression(TCLessExpression node, Object arg)
    {
        return relational("<", node, arg);
    }

    @Override
    public LeanExpr caseLessEqualExpression(TCLessEqualExpression node, Object arg)
    {
        return relational("\u2264", node, arg);
    }

    @Override
    public LeanExpr caseGreaterExpression(TCGreaterExpression node, Object arg)
    {
        return relational(">", node, arg);
    }

    @Override
    public LeanExpr caseGreaterEqualExpression(TCGreaterEqualExpression node, Object arg)
    {
        return relational("\u2265", node, arg);
    }

    @Override
    public LeanExpr caseDivideExpression(TCDivideExpression node, Object arg)
    {
        return numeric("/", node.left, node.right, node.getType(), arg);
    }

    @Override
    public LeanExpr casePlusExpression(TCPlusExpression node, Object arg)
    {
        return numeric("+", node.left, node.right, node.getType(), arg);
    }

    @Override
    public LeanExpr caseSubtractExpression(TCSubtractExpression node, Object arg)
    {
        return numeric("-", node.left, node.right, node.getType(), arg);
    }

    @Override
    public LeanExpr caseTimesExpression(TCTimesExpression node, Object arg)
    {
        return numeric("*", node.left, node.right, node.getType(), arg);
    }

    @Override
    public LeanExpr caseVariableExpression(TCVariableExpression node, Object arg)
    {
        return new LeanVar(LeanName.of(node.name.getName()));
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
    public LeanExpr caseForAllExpression(TCForAllExpression node, Object arg)
    {
        return quantified("\u2200", "\u2192", node.bindList, node.predicate, node, arg);
    }

    @Override
    public LeanExpr caseExistsExpression(TCExistsExpression node, Object arg)
    {
        return quantified("\u2203", "\u2227", node.bindList, node.predicate, node, arg);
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

    @Override
    public LeanExpr caseLenExpression(TCLenExpression node, Object arg)
    {
        return new LeanApp("Vdm.len", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseCardinalityExpression(TCCardinalityExpression node, Object arg)
    {
        return new LeanApp("Vdm.card", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseElementsExpression(TCElementsExpression node, Object arg)
    {
        return new LeanApp("Vdm.elems", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseTailExpression(TCTailExpression node, Object arg)
    {
        return new LeanApp("Vdm.tl", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseSeqEnumExpression(TCSeqEnumExpression node, Object arg)
    {
        List<LeanExpr> members = new ArrayList<LeanExpr>();

        for (TCExpression member: node.members)
        {
            members.add(member.apply(this, arg));
        }

        return new LeanSeqLit(members);
    }

    @Override
    public LeanExpr caseFieldExpression(TCFieldExpression node, Object arg)
    {
        return new LeanField(node.object.apply(this, arg),
            LeanName.of(node.field.getName()));
    }

    @Override
    public LeanExpr caseIsExpression(TCIsExpression node, Object arg)
    {
        if (node.basictype == null || !node.basictype.isNumeric(node.location))
        {
            return unsupported("is_ against"
                + (node.typename == null ? node.basictype : node.typename), node);
        }

        TCType tested = node.test.getType();

        if (!tested.isNumeric(tested.location)
            || isRational(node.basictype) != isRational(tested))
        {
            return unsupported("is_ across carriers: " + tested
                + " against " + node.basictype, node);
        }

        LeanExpr value = node.test.apply(this, arg);

        if (value instanceof Unsupported)
        {
            return value;
        }

        LeanExpr inv = node.basictype.apply(new LeanInvariantVisitor(), new InvariantSubject(value, "x"));

        return inv == null ? new LeanTrue() : inv;
    }

    @Override
    public LeanExpr caseMapDomainExpression(TCMapDomainExpression node, Object arg)
    {
        return new LeanField(node.exp.apply(this, arg), "dom");
    }

    @Override
    public LeanExpr caseMapRangeExpression(TCMapRangeExpression node, Object arg)
    {
        return new LeanField(node.exp.apply(this, arg), "rng");
    }

    @Override
    public LeanExpr caseInSetExpression(TCInSetExpression node, Object arg)
    {
        return new LeanBinary("\u2208", 
            node.left.apply(this, arg), node.right.apply(this, arg));
    }

    @Override
    public LeanExpr caseNotInSetExpression(TCNotInSetExpression node, Object arg)
    {
        return new LeanBinary("\u2209", 
            node.left.apply(this, arg), node.apply(this, arg));
    }

    @Override
    public LeanExpr caseApplyExpression(TCApplyExpression node, Object arg)
    {
        TCType rootType = node.root.getType();

        if (rootType.isMap(node.location))
        {
            return mapApply(node, arg);
        }

        if (rootType.isSeq(node.location))
        {
            return unsupported("sequence application needs the index-in-bounds "
                + "proof, which an expression context cannot get", node);
        }

        if (rootType.isFunction(node.location))
        {
            return functionApply(node, arg);
        }

        return unsupported("apply to " + rootType.getClass().getSimpleName(), node);
    }

    @Override
    public LeanExpr caseDivExpression(TCDivExpression node, Object arg)
    {
        return intBinary("Vdm.div", node, arg);
    }

    @Override
    public LeanExpr caseRemExpression(TCRemExpression node, Object arg)
    {
        return intBinary("Vdm.rem", node, arg);
    }

    @Override
    public LeanExpr caseModExpression(TCModExpression node, Object arg)
    {
        return intBinary("Vdm.mod", node, arg);
    }

    @Override
    public LeanExpr caseAbsoluteExpression(TCAbsoluteExpression node, Object arg)
    {
        return new LeanApp("abs", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseFloorExpression(TCFloorExpression node, Object arg)
    {
        return new LeanApp("Int.floor", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseIndicesExpression(TCIndicesExpression node, Object arg)
    {
        return new LeanApp("Vdm.inds", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseSeqConcatExpression(TCSeqConcatExpression node, Object arg)
    {
        return plainBinary("++", node, arg);
    }

    @Override
    public LeanExpr caseSetUnionExpression(TCSetUnionExpression node, Object arg)
    {
        return plainBinary("\u222a", node, arg);
    }

    @Override
    public LeanExpr caseSetIntersectExpression(TCSetIntersectExpression node, Object arg)
    {
        return plainBinary("\u2229", node, arg);
    }

    @Override
    public LeanExpr caseSetDifferenceExpression(TCSetDifferenceExpression node, Object arg)
    {
        return plainBinary("\\", node, arg);
    }

    @Override
    public LeanExpr caseSubsetExpression(TCSubsetExpression node, Object arg)
    {
        return plainBinary("\u2286", node, arg);
    }

    @Override
    public LeanExpr caseProperSubsetExpression(TCProperSubsetExpression node, Object arg)
    {
        return plainBinary("\u2282", node, arg);
    }

    @Override
    public LeanExpr caseDistUnionExpression(TCDistUnionExpression node, Object arg)
    {
        return new LeanApp("Vdm.dunion", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseRealLiteralExpression(TCRealLiteralExpression node, Object arg)
    {
        return new LeanRatLit(node.value.value);
    }

    @Override
    public LeanExpr caseMkTypeExpression(TCMkTypeExpression node, Object arg)
    {
        List<LeanExpr> args = new ArrayList<LeanExpr>();

        for (TCExpression a: node.args)
        {
            args.add(a.apply(this, arg));
        }

        return new LeanAnon(node.typename.getName(), args);
    }

    @Override
    public LeanExpr caseExists1Expression(TCExists1Expression node, Object arg)
    {
        String var = node.bind.pattern.apply(new LeanPatternVisitor(), null);

        if (var == null)
        {
            return unsupported("exists1 bind pattern "
                + node.bind.pattern.getClass().getSimpleName(), node);
        }

        LeanExpr body = node.predicate.apply(this, arg);

        if (node.bind instanceof TCTypeBind)
        {
            TCTypeBind typeBind = (TCTypeBind)node.bind;
            LeanType carrier = typeBind.type.apply(new LeanTypeVisitor(), null);

            if (carrier instanceof Unsupported)
            {
                return unsupported("exists1 carrier: "
                    + ((Unsupported)carrier).reason(), node);
            }

            LeanExpr guard = typeBind.type.apply(new LeanInvariantVisitor(), new InvariantSubject(var));

            return new LeanQuantifier("\u2203!", var, carrier, guard == null ? body : new LeanBinary("\u2227", guard, body));
        }

        if (node.bind instanceof TCSetBind)
        {
            return new LeanUnique(var, new LeanBinary("\u2227",
                new LeanBinary("\u2208", new LeanVar(var),
                    ((TCSetBind)node.bind).set.apply(this, arg)),
                body));
        }

        if (node.bind instanceof TCSeqBind)
        {
            return new LeanUnique(var, new LeanBinary("\u2227",
                new LeanBinary("\u2208", new LeanVar(var),
                    ((TCSeqBind)node.bind).sequence.apply(this, arg)),
                body
            ));
        }

        return unsupported("exists1 bind: "
            + node.bind.getClass().getSimpleName(), node);
    }

    @Override
    public LeanExpr caseIfExpression(TCIfExpression node, Object arg)
    {
        Facts outer = facts(arg);
        Facts.Kind forThen = thenKind(node.ifExp);
        Facts.Kind forElse = elseKind(node.ifExp);

        String hypothesis = null;
        Facts thenFacts = outer;
        Facts elseFacts = outer;

        if (forThen != null || forElse != null)
        {
            hypothesis = freshHypothesis();
            TCExpression subject = subjectOf(node.ifExp);

            if (forThen != null)
            {
                thenFacts = outer.with(forThen, subject, hypothesis);
            }
            else
            {
                elseFacts = outer.with(forElse, subject, hypothesis);
            }
        }

        LeanExpr elseResult = branch(node.elseExp, node.getType(), elseFacts, node);

        if (elseResult instanceof Unsupported)
        {
            return elseResult;
        }

        for (int i = node.elseList.size() - 1; i >= 0; i--)
        {
            TCElseIfExpression elseIf = node.elseList.get(i);
            LeanExpr inner = branch(elseIf.thenExp, node.getType(), outer, node);

            if (inner instanceof Unsupported)
            {
                return inner;
            }

            elseResult = new LeanIf(null, 
                elseIf.elseIfExp.apply(this, outer), inner, elseResult);
        }

        LeanExpr thenResult = branch(node.thenExp, node.getType(), thenFacts, node);

        if (thenResult instanceof Unsupported)
        {
            return thenResult;
        }

        return new LeanIf(hypothesis, node.ifExp.apply(this, outer), 
            thenResult, elseResult);
    }

    @Override
    public LeanExpr caseBooleanLiteralExpression(TCBooleanLiteralExpression node, Object arg)
    {
        return node.value.value ? new LeanTrue() : new LeanFalse();
    }

    @Override
    public LeanExpr caseCharLiteralExpression(TCCharLiteralExpression node, Object arg)
    {
        return new LeanCharLit(node.value.unicode);
    }

    @Override
    public LeanExpr caseStringLiteralExpression(TCStringLiteralExpression node, Object arg)
    {
        List<LeanExpr> chars = new ArrayList<LeanExpr>();

        for (char c: node.value.value.toCharArray())
        {
            chars.add(new LeanCharLit(c));
        }

        return new LeanSeqLit(chars);
    }

    @Override
    public LeanExpr caseQuoteLiteralExpression(TCQuoteLiteralExpression node, Object arg)
    {
        return new LeanQuote(LeanName.of(node.type.value));
    }

    @Override
    public LeanExpr caseCasesExpression(TCCasesExpression node, Object arg)
    {
        List<LeanMatch.Alt> alts = new ArrayList<LeanMatch.Alt>();

        for (TCCaseAlternative alt: node.cases)
        {
            String pattern = alt.pattern.apply(new LeanPatternVisitor(), null);

            if (pattern == null || !(pattern.startsWith(".") || pattern.equals("_")))
            {
                return unsupported("cases pattern "
                    + alt.pattern.getClass().getSimpleName(), node);
            }

            alts.add(new LeanMatch.Alt(pattern, alt.result.apply(this, arg)));
        }

        if (node.others != null)
        {
            alts.add(new LeanMatch.Alt("_", node.others.apply(this, arg)));
        }

        return new LeanMatch(node.exp.apply(this, arg), alts);
    }

    @Override
    public LeanExpr caseMuExpression(TCMuExpression node, Object arg)
    {
        List<LeanWith.Field> updates = new ArrayList<LeanWith.Field>();

        for (TCRecordModifier m: node.modifiers)
        {
            updates.add(new LeanWith.Field(
                LeanName.of(m.tag.getName()), m.value.apply(this, arg)));
        }

        return new LeanWith(node.record.apply(this, arg), updates);
    }

    @Override
    public LeanExpr caseNilExpression(TCNilExpression node, Object arg)
    {
        return new LeanQuote("none");
    }

    @Override
    public LeanExpr caseSetCompExpression(TCSetCompExpression node, Object arg)
    {
        if (node.bindings.size() != 1)
        {
            return unsupported("set comprehension over "
                + node.bindings.size() + " binds", node);
        }

        TCMultipleBind bind = node.bindings.get(0);

        if (!(bind instanceof TCMultipleSetBind))
        {
            return unsupported("set comprehension over "
                + bind.getClass().getSimpleName(), node);
        }

        if (bind.plist.size() != 1)
        {
            return unsupported("set comprehension binding "
                + bind.plist.size() + " variables", node);
        }

        String var = bind.plist.get(0).apply(new LeanPatternVisitor(), null);

        if (var == null)
        {
            return unsupported("set comprehension pattern "
                + bind.plist.get(0).getClass().getSimpleName(), node);
        }
        
        LeanExpr result = ((TCMultipleSetBind)bind).set.apply(this, arg);

        if (node.predicate != null)
        {
            result = new LeanApp(new LeanField(result, "filter"),
                new LeanLambda(var, node.predicate.apply(this, arg)));
        }

        LeanExpr element = node.first.apply(this, arg);

        if (!(element instanceof LeanVar && ((LeanVar)element).name.equals(var)))
        {
            result = new LeanApp(new LeanField(result, "image"),
                new LeanLambda(var, element));
        }

        return result;
    }

    @Override
    public LeanExpr caseLetDefExpression(TCLetDefExpression node, Object arg)
    {
        LeanExpr result = node.expression.apply(this, arg);

        for (int i = node.localDefs.size() - 1; i >= 0; i--)
        {
            TCDefinition def = node.localDefs.get(i);

            if (!(def instanceof TCValueDefinition))
            {
                return unsupported("let definition "
                    + def.getClass().getSimpleName(), node);
            }

            TCValueDefinition local = (TCValueDefinition)def;
            String var = local.pattern.apply(new LeanPatternVisitor(), null);

            if (var == null || var.equals("_"))
            {
                return unsupported("let pattern "
                    + local.pattern.getClass().getSimpleName(), node);
            }

            LeanType type = local.type.apply(new LeanTypeVisitor(), null);

            if (type instanceof Unsupported)
            {
                return unsupported("let " + var + ": "
                    + ((Unsupported)type).reason(), node);
            }

            result = new LeanLet(var, type, local.exp.apply(this, arg), result);
        }

        return result;
    }

    @Override
    public LeanExpr caseSetEnumExpression(TCSetEnumExpression node, Object arg)
    {
        List<LeanExpr> members = new ArrayList<LeanExpr>();

        for (TCExpression member: node.members)
        {
            members.add(member.apply(this, arg));
        }

        return new LeanSetLit(members);
    }

    @Override
    public LeanExpr caseSetRangeExpression(TCSetRangeExpression node, Object arg)
    {
        return new LeanApp(
            "Finset.Icc",
            node.first.apply(this, arg), node.last.apply(this, arg)
        );
    }

    @Override
    public LeanExpr casePowerSetExpression(TCPowerSetExpression node, Object arg)
    {
        return new LeanApp("Finset.powerset", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseDistConcatExpression(TCDistConcatExpression node, Object arg)
    {
        return new LeanApp("Vdm.conc", node.exp.apply(this, arg));
    }

    @Override
    public LeanExpr caseReverseExpression(TCReverseExpression node, Object arg)
    {
        return new LeanField(node.exp.apply(this, arg), "reverse");
    }

    @Override
    public LeanExpr caseHeadExpression(TCHeadExpression node, Object arg)
    {
        String h = facts(arg).find(Facts.Kind.NON_EMPTY, node.exp);

        if (h == null)
        {
            return unsupported("hd needs a proof that the sequence is not empty, "
                + "and no test in scope provides one", node);
        }

        return new LeanApp("Vdm.hd", node.exp.apply(this, arg), new LeanVar(h));
    }
}
