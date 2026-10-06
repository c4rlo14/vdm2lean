package vdm2lean.ln;

import com.fujitsu.vdmj.mapper.Mappable;

/**
 * Base of the Lean target tree.
 *
 * Constructors in this hierarchy only assign their fields.
 * 
 * Work that depends on the finished tree belongs in a pass over the tree.
 */
public abstract class LNNode implements Mappable
{
	/** Resource name of the mapping file, passed to ClassMapper. */
	public static final String MAPPINGS = "tc-ln.mappings";
}
