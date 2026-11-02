package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanMatch extends LeanExpr
{
    public static class Alt    
    {
        public final String pattern;
        public final LeanExpr result;

        public Alt(String pattern, LeanExpr result)
        {
            this.pattern = pattern;
            this.result = result;
        }
    }

    public final LeanExpr scrutinee;
    public final List<Alt> alts;

    public LeanMatch(LeanExpr scrutinee, List<Alt> alts)
    {
        this.scrutinee = scrutinee;
        this.alts = new ArrayList<Alt>(alts);
    }

    @Override
    public boolean compound()
    {
        return true;
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        scrutinee.references(into, bound);

        for (Alt a: alts)
        {
            a.result.references(into, bound);
        }
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("match ");
        scrutinee.print(sb, level);
        sb.append(" with");

        for (Alt a: alts)
        {
            sb.append("\n");
            tab(sb, level);
            sb.append("| ").append(a.pattern).append(" => ");
            a.result.print(sb, level);
        }
    }
}
