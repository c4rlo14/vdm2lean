package plugins;

import com.fujitsu.vdmj.lex.Dialect;
import com.fujitsu.vdmj.plugins.AnalysisCommand;
import com.fujitsu.vdmj.plugins.AnalysisPlugin;
import com.fujitsu.vdmj.plugins.HelpList;

import commands.LeanCommand;

/**
 * A VDMJ Plugin to enable the vdm2lean translate features.
 */
public class LeanPluginVDMJ extends AnalysisPlugin
{
	public static AnalysisPlugin factory(Dialect dialect)
	{
		return new LeanPluginVDMJ();
	}
	
	@Override
	public String getName()
	{
		return "V2Lean";
	}

	@Override
	public void init()
	{
		// Everything done via getCommand()
	}

	@Override
	public AnalysisCommand getCommand(String line)
	{
		String[] argv = line.split("\\s+");
		
		if (argv[0].equals("lean"))
		{
			return new LeanCommand(line);
		}

		if (argv[0].equals("tree"))
		{
			return new commands.TreeCommand(line);
		}
		
		return null;
	}
	
	@Override
	public HelpList getCommandHelp()
	{
		return new HelpList(LeanCommand.HELP);
	}
}
