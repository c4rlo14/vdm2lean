package vdm2lean.lean;

import java.util.HashSet;
import java.util.Set;

public class LeanIf extends LeanExpr
{
    public final LeanExpr test;    
    public final LeanExpr thenExpr;    
    public final LeanExpr elseExpr;
    public final String hypothesis;
    
    public LeanIf(String hypothesis, LeanExpr test, LeanExpr thenExpr, LeanExpr elseExpr)
    {
        this.hypothesis = hypothesis;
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

        Set<String> inner = bound;

        if (hypothesis != null)
        {
            inner = new HashSet<String>(bound);
            inner.add(hypothesis);
        }

        thenExpr.references(into, inner);
        elseExpr.references(into, inner);
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("if ");

        if (hypothesis != null)
        {
            sb.append(hypothesis).append(" : ");
        }

        test.print(sb, level);
        sb.append(" then ");
        thenExpr.print(sb, level);
        sb.append(" else ");
        elseExpr.print(sb, level);
    }
}
