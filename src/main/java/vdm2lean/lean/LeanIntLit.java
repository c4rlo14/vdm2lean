package vdm2lean.lean;

import java.util.Set;

public class LeanIntLit extends LeanExpr
{
    public final long value;
    
    public LeanIntLit(long value)
    {
        this.value = value;
    }

    @Override
    public boolean compound()
    {
        return value < 0;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(value);
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}
}
