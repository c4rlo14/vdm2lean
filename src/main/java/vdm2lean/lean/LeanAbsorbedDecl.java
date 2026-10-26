package vdm2lean.lean;

public class LeanAbsorbedDecl extends LeanDecl implements Inexpressible
{
    private final String reason;    
    private final String vdmSource;
    
    public LeanAbsorbedDecl(String reason, String vdmSource)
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
        sb.append("/- ABSORBED BY LEAN'S OWN CHECKER\n");
        tab(sb, level);
        sb.append("  ").append(vdmSource).append("\n");
        tab(sb, level);
        sb.append("  ").append(reason).append(" -/\n");
    }
}
