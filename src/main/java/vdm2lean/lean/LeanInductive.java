package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanInductive extends LeanDecl
{
    public final String name;
    public final List<String> constructors;
    public final String comment;
    
    public LeanInductive(String name, List<String> constructors, String comment)
    {
        this.name = name;
        this.constructors = new ArrayList<String>(constructors);
        this.comment = comment;
    }

    @Override public String declaredName() { return name; }
    @Override public String source() { return comment; }

    @Override
    public void references(Set<String> into, Set<String> bound) {}

    @Override
    public void print(StringBuilder sb, int level)
    {
        if (comment != null)
        {
            tab(sb, level);
            sb.append("-- ").append(comment).append("\n");
        }

        tab(sb, level);
        sb.append("inductive ").append(name).append(" where\n");

        for (String c: constructors)
        {
            tab(sb, level + 1);
            sb.append("| ").append(c).append("\n");
        }

        tab(sb, level + 1);
        sb.append("deriving DecidableEq\n");
    }
}
