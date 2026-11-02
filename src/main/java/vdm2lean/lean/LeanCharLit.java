package vdm2lean.lean;

import java.util.Set;

public class LeanCharLit extends LeanExpr
{
    public final char value;
    
    public LeanCharLit(char value)
    {
        this.value = value;
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}

    @Override
    public void print(StringBuilder sb, int level)
    {
        switch (value)
        {
            case '\'': sb.append("'\\''"); return;
            case '\\': sb.append("'\\\\'"); return;
            case '\n': sb.append("'\\n'"); return;
            case '\t': sb.append("'\\t'"); return;
            case '\r': sb.append("'\\r'"); return;
            default:   break;
        }

        if (value < 32 || value == 127)
        {
            sb.append("(Char.ofNat ").append((int)value).append(")");
            return;
        }

        sb.append("'").append(value).append("'");
    }
}
