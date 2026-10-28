package vdm2lean.lean;

import java.util.Set;

public class LeanTrue extends LeanExpr
{
    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("True");
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}
}
