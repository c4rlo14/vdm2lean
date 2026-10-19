package vdm2lean.lean;


/** (e : T), a type ascription, which is how a numeric coercion is written in Lean. */
public class LeanAscribe extends LeanExpr
{
    public final LeanExpr expr;
    public final LeanType type;
    
    public LeanAscribe(LeanExpr expr, LeanType type)
    {
        this.expr = expr;
        this.type = type;
    }

    @Override
    public boolean compound()
    {
        return false;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("(");
        expr.print(sb, level);
        sb.append(" : ");
        type.print(sb, level);
        sb.append(")");
    }
}
