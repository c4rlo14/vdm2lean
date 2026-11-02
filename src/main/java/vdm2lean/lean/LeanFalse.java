package vdm2lean.lean;

import java.util.Set;

public class LeanFalse extends LeanExpr
{
    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("False");
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}
}
