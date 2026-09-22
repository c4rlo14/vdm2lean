package vdm2lean.tr.expressions;

import com.fujitsu.vdmj.lex.LexLocation;
import com.fujitsu.vdmj.tc.expressions.TCPreExpression;

import vdm2lean.lex.IsaToken;
import vdm2lean.messages.IsaErrorMessage;
import vdm2lean.tr.TRNode;
import vdm2lean.tr.expressions.visitors.TRExpressionVisitor;
import vdm2lean.tr.types.TRBasicType;
import vdm2lean.tr.types.TRType;

public class TRPreExpression extends TRExpression {
    
    public final TRExpression function;
    public final TRExpressionList args;

    public TRPreExpression(LexLocation location, TCPreExpression tc, TRExpression function, TRExpressionList args, TRType exptype)
    {
        super(location, tc, exptype);
        this.function = function;
        this.args = args;
    }

    @Override
    public void setup()
    {
        super.setup();
        TRNode.setup(function, args);
    }

    @Override
    protected TRType getBestGuessType()
    {
        return TRBasicType.boolType(location);
    }
    
    @Override
    public IsaToken isaToken() {
        return IsaToken.PRE;
    }

    @Override
    public <R, S> R apply(TRExpressionVisitor<R, S> visitor, S arg) {
        return visitor.casePreExpression(this, arg);
    }

    @Override
    public String translate() {
        StringBuilder sb = new StringBuilder();
        sb.append(isaToken().toString());
        sb.append(IsaToken.UNDERSCORE.toString());
        sb.append(IsaToken.LPAREN.toString());
        sb.append(function.translate());
        sb.append(args.getSemanticSeparator());
        sb.append(args.getFormattingSeparator());
        sb.append(args.translate());
        sb.append(IsaToken.RPAREN.toString());
        report(IsaErrorMessage.PLUGIN_NYI_2P, "translation", "function pre expression");
        return sb.toString();
    } 
}
