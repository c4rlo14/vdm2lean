package vdm2lean.lean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/** A type applied to arguments: List Char, Finset Int, ... */
public class LeanTypeApp extends LeanType
{
    public final String name;
    public final List<LeanType> args;

    public LeanTypeApp(String name, LeanType... args)
    {
        this.name = name;
        this.args = new ArrayList<LeanType>(Arrays.asList(args));
    }

    @Override
    public boolean compound()
    {
        return !args.isEmpty(); 
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(name);

        for (LeanType a: args)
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
        into.add(name);

        for (LeanType a: args)
        {
            a.references(into, bound);
        }
    }
}
