package vdm2lean.lean;

import java.util.Set;

public class LeanTheorem extends LeanDecl
{
    public final String name;
    public final LeanExpr statement;
    public final String proof;
    public final String comment;
    
    public LeanTheorem(String name, LeanExpr statement, String proof, String comment)
    {
        this.name = name;
        this.statement = statement;
        this.proof = proof;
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
        sb.append("theorem ").append(name).append(" :\n");
        tab(sb, level + 1);
        statement.print(sb, level + 1);
        sb.append(" := by\n");
        
        for (String line: proof.split("\n"))
        {
            tab(sb, level + 1);
            sb.append(line).append("\n");
        }
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        statement.references(into, bound);
    }

    @Override public String declaredName() { return name; }
    @Override public String source() { return comment; }
}
