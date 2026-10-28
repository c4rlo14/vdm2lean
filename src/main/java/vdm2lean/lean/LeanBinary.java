package vdm2lean.lean;

import java.util.Set;

public class LeanBinary extends LeanExpr
{
    public final String op;
    public final LeanExpr left;
    public final LeanExpr right;
    
    public LeanBinary(String op, LeanExpr left, LeanExpr right)
    {
        this.op = op;
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean compound()
    {
        return true;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        if (left.compound())
        {
            sb.append("(");
            left.print(sb, level);
            sb.append(")");
        }
        else
        {
            left.print(sb, level);
        }

        sb.append(" ").append(op).append(" ");

        if (right.compound())
        {
            sb.append("(");
            right.print(sb, level);
            sb.append(")");
        }
        else
        {
            right.print(sb, level);
        }
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        left.references(into, bound);
        right.references(into, bound);
    }
}
