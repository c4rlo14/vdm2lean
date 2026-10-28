package vdm2lean.lean;

import java.util.Set;

public class LeanField extends LeanExpr
{
    public final LeanExpr object;
    public final String field;
    
    public LeanField(LeanExpr object, String field)
    {
        this.object = object;
        this.field = field;
    }

    @Override
    public boolean compound()
    {
        return false;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        if (object.compound())
        {
            sb.append("(");
            object.print(sb, level);
            sb.append(")");
        }
        else
        {
            object.print(sb, level);
        }

        sb.append(".").append(field);
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        object.references(into, bound);
    }
}
