package vdm2lean.lean;

import java.util.Set;

public class LeanUnsupportedType extends LeanType implements Unsupported
{
    private final String reason;
    private final String vdmSource;
    
    public LeanUnsupportedType(String reason, String vdmSource)
    {
        this.reason = reason;
        this.vdmSource = vdmSource;
    }

    @Override public String reason() { return reason; }
    @Override public String vdmSource() { return vdmSource; }

    @Override
    public void print(StringBuilder sb, int level)
    {
        sb.append("/- unsupported type: ").append(reason).append(" -/");
    }

    @Override
    public void references(Set<String> into, Set<String> bound) {}
}
