package vdm2lean.lean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LeanApp extends LeanExpr
{
    public final String fn;
    public final List<LeanExpr> args;
    
    public LeanApp(String fn, LeanExpr... args)
    {
        this.fn = fn;
        this.args = new ArrayList<LeanExpr>(Arrays.asList(args));
    }

    @Override
    public boolean compound()
    {
        return !args.isEmpty();
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(fn);

        for (LeanExpr a: args)
        {
            sb.append(" ");

            if (a.compound())
            {
                sb.append("(");
                a.print(sb, level);
                sb.append(")");
            }
            else
            {
                a.print(sb, level);
            }
        }
    }
}
