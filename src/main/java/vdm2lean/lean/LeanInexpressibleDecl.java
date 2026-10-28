package vdm2lean.lean;

import java.util.Set;

public class LeanInexpressibleDecl extends LeanDecl implements Inexpressible
{
    private final String reason;    
    private final String vdmSource;
    
    public LeanInexpressibleDecl(String reason, String vdmSource)
    {
        this.reason = reason;
        this.vdmSource = vdmSource;
    }

    @Override public String reason() { return reason; }
    @Override public String vdmSource() { return vdmSource; }

    @Override
    public void print(StringBuilder sb, int level)
    {
        tab(sb, level);
        sb.append("/- INEXPRESSIBLE IN A TOTAL LOGIC\n");
        tab(sb, level);
        sb.append("  ").append(vdmSource).append("\n");
        tab(sb, level);
        sb.append("  ").append(reason).append(" -/\n");
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}

    @Override public String declaredName() { return null; }
    @Override public String source() { return vdmSource; }
}
