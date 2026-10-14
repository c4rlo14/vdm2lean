package vdm2lean.lean;

public class LeanBinder extends LeanNode
{
    public final String name;
    public final LeanType type;
    
    public LeanBinder(String name, LeanType type)
    {
        this.name = name;
        this.type = type;
    }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("(").append(name).append(" : ");
        type.print(sb, level);
        sb.append(")");
    }
}
