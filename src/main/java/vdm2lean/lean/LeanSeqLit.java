package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanSeqLit extends LeanExpr
{
    public final List<LeanExpr> members;
    
    public LeanSeqLit(List<LeanExpr> members)
    {
        this.members = new ArrayList<LeanExpr>(members);
    }

    @Override
    public boolean compound()
    {
        return false;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("[");

        for (int i = 0; i < members.size(); i++)
        {
            if (i > 0)
            {
                sb.append(", ");
            }

            members.get(i).print(sb, level);
        }

        sb.append("]");
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        for (LeanExpr m: members)
        {
            m.references(into, bound);
        }
    }
}
