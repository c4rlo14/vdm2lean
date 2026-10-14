package vdm2lean.lean;

public class LeanQuantifier extends LeanExpr
{
    public final String kind;
    public final String var;
    public final LeanType type;
    public final LeanExpr body;
    
    public LeanQuantifier(String kind, String var, LeanType type, LeanExpr body)
    {
        this.kind = kind;
        this.var = var;
        this.type = type;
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
        sb.append(kind).append(" ").append(var).append(" : ");
        type.print(sb, level);
        sb.append(", ");
        body.print(sb, level);
    }
}
