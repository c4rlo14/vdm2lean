package vdm2lean.lean;

import java.util.Set;

/** Root of the Lean target tree */
public abstract class LeanNode
{
    public abstract void print(StringBuilder sb, int level);
    public abstract void references(Set<String> into, Set<String> bound);

    protected static void tab(StringBuilder sb, int level)
    {
        for (int i = 0; i < level; i++)
        {
            sb.append("  ");
        }
    }

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        print(sb, 0);
        return sb.toString();
    }
}
