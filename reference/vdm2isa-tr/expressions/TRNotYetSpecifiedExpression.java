package vdm2lean.tr.expressions;

import com.fujitsu.vdmj.lex.LexLocation;
import com.fujitsu.vdmj.tc.expressions.TCNotYetSpecifiedExpression;

import vdm2lean.lex.IsaToken;
import vdm2lean.tr.expressions.visitors.TRExpressionVisitor;
import vdm2lean.tr.types.TRType;

public class TRNotYetSpecifiedExpression extends TRExpression {
    
	private static final long serialVersionUID = 1L;

    public TRNotYetSpecifiedExpression(LexLocation location, TCNotYetSpecifiedExpression tc, TRType exptype)
    {
        super(location, tc, exptype);
    }

    @Override
    public IsaToken isaToken() {
        return IsaToken.UNDEFINED;
    }

    @Override
    public String translate() {
        return isaToken().toString();
    }

	@Override
	public <R, S> R apply(TRExpressionVisitor<R, S> visitor, S arg)
	{
		return visitor.caseNotYetSpecifiedExpression(this, arg);
	}
}
