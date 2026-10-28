package vdm2lean.lean;

import java.util.Set;

public class LeanUnary extends LeanExpr
{
    public final String op;
    public final LeanExpr expr;
    
    public LeanUnary(String op, LeanExpr expr)
    {
        this.op = op;
        this.expr = expr;
    }

    @Override
    public boolean compound()
    {
        return true;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(op);

        if (expr.compound())
        {
            sb.append("(");
            expr.print(sb, level);
            sb.append(")");
        }
        else
        {
            expr.print(sb, level);
        }
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        expr.references(into, bound);
    }
}
