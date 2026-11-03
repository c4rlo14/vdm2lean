package vdm2lean.lean;

import java.util.HashSet;
import java.util.Set;

public class LeanLet extends LeanExpr
{
    public final String var;
    public final LeanType type;
    public final LeanExpr value;
    public final LeanExpr body;
    
    public LeanLet(String var, LeanType type, LeanExpr value, LeanExpr body)
    {
        this.var = var;
        this.type = type;
        this.value = value;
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
        value.references(into, bound);

        Set<String> inner = new HashSet<String>(bound);
        inner.add(var);
        body.references(into, inner);
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("let ").append(var).append(" : ");
        type.print(sb, level);
        sb.append(" := ");
        value.print(sb, level);
        sb.append("\n");
        tab(sb, level);
        body.print(sb, level);
    }
}
