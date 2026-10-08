package vdm2lean.lean;

/**
 * Implemented by every node standing in for a construct
 * outside the subset.
 */
public interface Unsupported
{
    String reason();
    String vdmSource();    
}
