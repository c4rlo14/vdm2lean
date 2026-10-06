package commands;

import com.fujitsu.vdmj.mapper.ClassMapper;
import com.fujitsu.vdmj.plugins.AnalysisCommand;
import com.fujitsu.vdmj.plugins.analyses.TCPlugin;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import vdm2lean.ln.LNNode;
import vdm2lean.ln.modules.LNModule;
import vdm2lean.ln.modules.LNModuleList;

/**
 * Diagnostic command. Maps the type-checked tree onto the Lean tree and prints
 * what came out. It produces no Lean and writes no files: the only question it
 * answers is whether the conversion happened.
 */
public class TreeCommand extends AnalysisCommand
{
	private final static String CMD = "tree";
	public final static String HELP = CMD + " - map the type-checked tree to the Lean tree and print it";

	public TreeCommand(String line)
	{
		super(line);

		if (!argv[0].equals(CMD))
		{
			throw new IllegalArgumentException("Usage: " + HELP);
		}
	}

	@Override
	public String run(String line)
	{
		try
		{
			TCPlugin tc = registry.getPlugin("TC");
			TCModuleList modules = tc.getTC();

			LNModuleList converted =
				ClassMapper.getInstance(LNNode.MAPPINGS).init().convert(modules);

			StringBuilder sb = new StringBuilder();
			sb.append("Mapped ").append(converted.size()).append(" module(s):\n");

			for (LNModule module: converted)
			{
				sb.append("  ").append(module).append("\n");
			}

			return sb.toString();
		}
		catch (Throwable t)
		{
			t.printStackTrace();
			return "tree failed: " + t;
		}
	}
}
