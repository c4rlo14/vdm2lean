package vdm2lean.lean;

import java.util.HashSet;
import java.util.Set;

/** Bounded quantification over a collection: ∀ x ∈ s, body. */
public class LeanBoundedQuantifier extends LeanExpr
{
    public final String symbol;
    public final String var;
    public final LeanExpr collection;
    public final LeanExpr body;

    public LeanBoundedQuantifier(String symbol, String var, LeanExpr collection, LeanExpr body)
    {
        this.symbol = symbol;
        this.var = var;
        this.collection = collection;
        this.body = body;
    }

    @Override
    public boolean compound()
    {
        return true;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(symbol).append(" ").append(var).append(" \u2208 ");

        if (collection.compound())
        {
            sb.append("(");
            collection.print(sb, level);
            sb.append(")");
        }
        else
        {
            collection.print(sb, level);
        }

        sb.append(", ");
        body.print(sb, level);
    }

    @Override
    public void references(Set<String> into, Set<String> bound)
    {
        collection.references(into, bound);

        Set<String> inner = new HashSet<String>(bound);
        inner.add(var);
        body.references(into, inner);
    }
}
