package vdm2lean.lean;

import java.util.Set;

public class LeanAbbrev extends LeanDecl
{
    public final String name;
    public final LeanType body;
    public final String comment;

    public LeanAbbrev(String name, LeanType body, String comment)
    {
        this.name = name;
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

        tab(sb, level);
        sb.append("abbrev ").append(name).append(" := ");
        body.print(sb, level);
        sb.append("\n");
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        body.references(into, bound);
    }

    @Override public String declaredName() { return name; }
    @Override public String source() { return comment; }
}
