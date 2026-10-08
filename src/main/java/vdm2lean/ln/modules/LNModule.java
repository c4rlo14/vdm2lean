package vdm2lean.ln.modules;

import com.fujitsu.vdmj.tc.lex.TCIdentifierToken;
import com.fujitsu.vdmj.tc.modules.TCModule;

import vdm2lean.lean.LeanFile;
import vdm2lean.ln.LNNode;
import vdm2lean.ln.definitions.LNDefinition;
import vdm2lean.ln.definitions.LNDefinitionList;

/** A VDM module */
public class LNModule extends LNNode
{
	/** The source node */
	public final TCModule vdm;
	public final TCIdentifierToken name;
	public final LNDefinitionList defs;

	public LNModule(TCModule vdm, TCIdentifierToken name, LNDefinitionList defs)
	{
		this.vdm = vdm;
		this.name = name;
		this.defs = defs;
	}

	public vdm2lean.lean.LeanFile toLean()
	{
		LeanFile file = new LeanFile("Generated from " + name + " by vdm2lean.");

		for (LNDefinition d: defs)
		{
			file.decls.add(d.toLean());
		}

		return file;
	}

	@Override
	public String toString()
	{
		StringBuilder sb = new StringBuilder("LNModule(" + name + ")");

		for (LNDefinition d: defs)
		{
			sb.append("\n    ").append(d);
		}

		return sb.toString();
	}
}
