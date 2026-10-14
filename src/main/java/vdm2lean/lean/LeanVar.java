package vdm2lean.lean;

public class LeanVar extends LeanExpr
{
    public final String name;
    
    public LeanVar(String name)
    {
        this.name = name;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(name);
    }
}
