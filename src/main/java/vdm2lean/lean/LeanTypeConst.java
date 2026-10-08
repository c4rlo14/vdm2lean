package vdm2lean.lean;

public class LeanTypeConst extends LeanType
{
    public final String name;
    
    public LeanTypeConst(String name)
    {
        this.name = name;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append(name);
    }
}
