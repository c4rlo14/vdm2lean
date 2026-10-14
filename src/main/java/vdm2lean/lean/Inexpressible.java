package vdm2lean.lean;


/** An obligation that no total logic can state. */
public interface Inexpressible
{
    String reason();
    String vdmSource();    
}
