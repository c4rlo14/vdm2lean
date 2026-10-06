package vdm2lean.ln.modules;

import com.fujitsu.vdmj.tc.lex.TCIdentifierToken;
import com.fujitsu.vdmj.tc.modules.TCModule;
import vdm2lean.ln.LNNode;

/**
 * A VDM module
 */
public class LNModule extends LNNode
{
	/** The source node */
	public final TCModule vdm;
	public final TCIdentifierToken name;

	public LNModule(TCModule vdm, TCIdentifierToken name)
	{
		this.vdm = vdm;
		this.name = name;
	}

	@Override
	public String toString()
	{
		return "LNModule(" + name + ")";
	}
}
