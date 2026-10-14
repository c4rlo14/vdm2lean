package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;

public class LeanDef extends LeanDecl
{
    public final List<String> attributes = new ArrayList<String>();
    public final List<LeanBinder> params = new ArrayList<LeanBinder>();
    public final String name;
    public final LeanType resultType;
    public final LeanExpr body;
    public final String comment;
    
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
    }
}
