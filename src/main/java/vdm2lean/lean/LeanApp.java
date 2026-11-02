package vdm2lean.lean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class LeanApp extends LeanExpr
{
    public final LeanExpr fn;
    public final List<LeanExpr> args;
    
    public LeanApp(String fn, LeanExpr... args)
    {
        this(new LeanVar(fn), args);
    }

    public LeanApp(LeanExpr fn, LeanExpr... args)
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
        if (fn.compound())
        {
            sb.append("(");
            fn.print(sb, level);
            sb.append(")");
        }
        else
        {
            fn.print(sb, level);
        }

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

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        fn.references(into, bound);

        for (LeanExpr a: args)
        {
            a.references(into, bound);
        }
    }
}
