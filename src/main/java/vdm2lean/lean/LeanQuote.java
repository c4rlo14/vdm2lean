package vdm2lean.lean;

import java.util.Set;

public class LeanQuote extends LeanExpr
{
    public final String name;
    
    public LeanQuote(String name)
    {
        this.name = name;
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(".").append(name);
    }
}
