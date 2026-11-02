package vdm2lean.lean;

import java.util.Set;

public class LeanIf extends LeanExpr
{
    public final LeanExpr test;    
    public final LeanExpr thenExpr;    
    public final LeanExpr elseExpr;
    
    public LeanIf(LeanExpr test, LeanExpr thenExpr, LeanExpr elseExpr)
    {
        this.test = test;
        this.thenExpr = thenExpr;
        this.elseExpr = elseExpr;
    }

    @Override
    public boolean compound()
    {
        return true;
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        test.references(into, bound);
        thenExpr.references(into, bound);
        elseExpr.references(into, bound);
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("if ");
        test.print(sb, level);
        sb.append(" then ");
        thenExpr.print(sb, level);
        sb.append(" else ");
        elseExpr.print(sb, level);
    }
}
