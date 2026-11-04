package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanSetLit extends LeanExpr
{
    public final List<LeanExpr> members;
    
    public LeanSetLit(List<LeanExpr> members)
    {
        this.members = new ArrayList<LeanExpr>(members);
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        for (LeanExpr m: members)
        {
            m.references(into, bound);
        }
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        if (members.isEmpty())
        {
            sb.append("\u2205");
            return;
        }

        sb.append("{");

        for (int i = 0; i < members.size(); i++)
        {
            if (i > 0)
            {
                sb.append(", ");
            }

            members.get(i).print(sb, level);
        }

        sb.append("}");
    }
}
