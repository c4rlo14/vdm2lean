package vdm2lean.lean;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LeanDef extends LeanDecl
{
    public final List<String> attributes = new ArrayList<String>();
    public final List<LeanBinder> params = new ArrayList<LeanBinder>();
    public final String name;
    public final LeanType resultType;
    public final LeanExpr body;
    public final String comment;
    public String measureName = null;
    public String decreasingBy = null;
    public boolean faithful = true;
    
    public LeanDef(String name, LeanType resultType, LeanExpr body, String comment)
    {
        this.name = name;
        this.resultType = resultType;
        this.body = body;
        this.comment = comment;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        if (comment != null)
        {
            tab(sb, level);
            sb.append("-- ").append(comment).append("\n");
        }

        if (!attributes.isEmpty())
        {
            tab(sb, level);
            sb.append("@[").append(String.join(", ", attributes)).append("]\n");
        }

        tab(sb, level);
        sb.append("def ").append(name);

        for (LeanBinder p: params)
        {
            sb.append(" ");
            p.print(sb, level);
        }

        sb.append(" : ");
        resultType.print(sb, level);
        sb.append(" :=\n");
        tab(sb, level + 1);
        body.print(sb, level + 1);
        sb.append("\n");

        if (measureName != null)
        {
            tab(sb, level);
            sb.append("termination_by (").append(measureName);

            for (LeanBinder p: params)
            {
                sb.append(" ").append(p.name);
            }

            sb.append(").toNat\n");

            tab(sb, level);
            sb.append("decreasing_by ").append(decreasingBy).append("\n");
        }
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        Set<String> inner = new HashSet<String>(bound);

        for (LeanBinder p: params)
        {
            p.references(into, inner);
            inner.add(p.name);
        }

        resultType.references(into, inner);
        body.references(into, inner);

        if (measureName != null)
        {
            into.add(measureName);
        }
    }

    @Override public String declaredName() { return name; }
    @Override public String source() { return comment; }
}
