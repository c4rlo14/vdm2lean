package vdm2lean.lean;

import java.util.HashSet;
import java.util.Set;

public class LeanUnique extends LeanExpr
{
    public final String var;
    public final LeanExpr body;
    
    public LeanUnique(String var, LeanExpr body)
    {
        this.var = var;
        this.body = body;
    }

    @Override
    public boolean compound()
    {
        return true;
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        Set<String> inner = new HashSet<String>(bound);
        inner.add(var);
        body.references(into, inner);
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("\u2203! ").append(var).append(", ");
        body.print(sb, level);
    }
}
