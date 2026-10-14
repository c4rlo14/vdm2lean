package vdm2lean.lean;

public class LeanTrue extends LeanExpr
{
    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("True");
    }    
}
