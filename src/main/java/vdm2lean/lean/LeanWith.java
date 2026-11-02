package vdm2lean.lean;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LeanWith extends LeanExpr
{
    public static class Field
    {
        public final String name;
        public final LeanExpr value;

        public Field(String name, LeanExpr value)
        {
            this.name = name;
            this.value = value;
        }
    }

    public final LeanExpr base;
    public final List<Field> updates;

    public LeanWith(LeanExpr base, List<Field> updates)
    {
        this.base = base;
        this.updates = new ArrayList<Field>(updates);
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        base.references(into, bound);

        for (Field f: updates)
        {
            f.value.references(into, bound);
        }
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("{ ");
        base.print(sb, level);
        sb.append(" with ");

        for (int i = 0; i < updates.size(); i++)
        {
            if (i > 0)
            {
                sb.append(", ");
            }

            sb.append(updates.get(i).name).append(" := ");
            updates.get(i).value.print(sb, level);
        }

        sb.append(" }");
    }
}
