package vdm2lean.lean;

public class LeanUnsupportedDecl extends LeanDecl implements Unsupported
{
    private final String reason;
    private final String vdmSource;
    
    public LeanUnsupportedDecl(String reason, String vdmSource)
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
        sb.append("/- NOT TRANSLATED: ").append(reason).append("\n");
        tab(sb, level);
        sb.append("   ").append(vdmSource).append(" -/\n");
    }
}
