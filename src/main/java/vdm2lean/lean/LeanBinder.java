package vdm2lean.lean;

import java.util.Set;

public class LeanBinder extends LeanNode
{
    public final String name;
    public final LeanType type;
    
    public LeanBinder(String name, LeanType type)
    {
        this.name = name;
        this.type = type;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("(").append(name).append(" : ");
        type.print(sb, level);
        sb.append(")");
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        type.references(into, bound);
    }
}
