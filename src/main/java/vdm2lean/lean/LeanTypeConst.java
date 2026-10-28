package vdm2lean.lean;

import java.util.Set;

public class LeanTypeConst extends LeanType
{
    public final String name;
    
    public LeanTypeConst(String name)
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
        into.add(name);
    }
}
