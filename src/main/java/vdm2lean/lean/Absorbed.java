package vdm2lean.lean;

/** An obligation Lean's own checker requires somewhere else. */
public interface Absorbed
{
    String reason();
    String vdmSource();    
}
