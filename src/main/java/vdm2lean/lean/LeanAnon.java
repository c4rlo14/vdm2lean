package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanAnon extends LeanExpr
{
    public final String typeName;
    public final List<LeanExpr> args;
    
    public LeanAnon(String typeName, List<LeanExpr> args)
    {
        this.typeName = typeName;
        this.args = new ArrayList<LeanExpr>(args);
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        into.add(typeName);

        for (LeanExpr a: args)
        {
            a.references(into, bound);
        }
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("\u27e8");

        for (int i = 0; i < args.size(); i++)
        {
            if (i > 0)
            {
                sb.append(", ");
            }

            args.get(i).print(sb, level);
        }

        sb.append("\u27e9");
    }
}
