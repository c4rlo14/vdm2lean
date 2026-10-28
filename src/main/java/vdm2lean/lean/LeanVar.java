package vdm2lean.lean;

import java.util.Set;

public class LeanVar extends LeanExpr
{
    public final String name;
    
    public LeanVar(String name)
    {
        this.name = name;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(name);
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        if (!bound.contains(name))
        {
            into.add(name);
        }
    }
}
