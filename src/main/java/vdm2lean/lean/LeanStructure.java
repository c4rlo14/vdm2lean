package vdm2lean.lean;

import java.util.List;

public class LeanStructure extends LeanDecl
{
    public static class Field    
    {
        public final String name;
        public final LeanType type;

        public Field(String name, LeanType type)
        {
            this.name = name;
            this.type = type;
        }
    }

    public final String name;
    public final List<Field> fields;
    public final String comment;

    public LeanStructure(String name, List<Field> fields, String comment)
    {
        this.name = name;
        this.fields = fields;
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
        sb.append("structure ").append(name).append(" where\n");

        for (Field f: fields)
        {
            tab(sb, level + 1);
            sb.append(f.name).append(" : ");
            f.type.print(sb, level + 1);
            sb.append("\n");
        }
    }
}
