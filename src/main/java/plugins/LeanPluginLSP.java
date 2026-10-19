package plugins;

import java.io.File;

import com.fujitsu.vdmj.Settings;
import com.fujitsu.vdmj.lex.Dialect;
import com.fujitsu.vdmj.plugins.HelpList;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import commands.TranslateCommandLSP;
import json.JSONObject;
import lsp.Utils;
import rpc.RPCDispatcher;
import rpc.RPCErrors;
import rpc.RPCMessageList;
import rpc.RPCRequest;
import vdm2lean.LeanTranslator;
import vdmj.commands.AnalysisCommand;
import workspace.Diag;
import workspace.PluginRegistry;
import workspace.plugins.AnalysisPlugin;
import workspace.plugins.POPlugin;
import workspace.plugins.TCPlugin;

public class LeanPluginLSP extends AnalysisPlugin
{
	public static AnalysisPlugin factory(Dialect dialect)
	{
		return new LeanPluginLSP();
	}

	@Override
	public String getName()
	{
		return "V2Lean";
	}

	@Override
	public void init()
	{
		RPCDispatcher dispatcher = RPCDispatcher.getInstance();
		dispatcher.register(new LeanHandler(), "slsp/v2lean");
	}

	/**
	 * Called by LeanHandler when an "slsp/v2lean" request arrives. The request carries
	 * a "saveUri" naming the directory the generated Lean should be written to.
	 */
	public RPCMessageList analyse(RPCRequest request)
	{
		try
		{
			if (Settings.dialect != Dialect.VDM_SL)
			{
				return new RPCMessageList(request, RPCErrors.InvalidRequest,
					"translate only supports VDM-SL");
			}

			JSONObject params = request.get("params");
			File saveUri = Utils.uriToFile(params.get("saveUri"));

			PluginRegistry reg = PluginRegistry.getInstance();

			TCPlugin tc = reg.getPlugin("TC");
			TCModuleList modules = tc.getTC();

			POPlugin po = reg.getPlugin("PO");
			ProofObligationList polist = (po == null) ? null : po.getProofObligations();

			String report = new LeanTranslator().translate(modules, polist, saveUri);
			Diag.info("vdm2lean: %s", report);

			return new RPCMessageList(request, new JSONObject("uri", saveUri.toURI().toString(), "report", report));
		}
		catch (Exception e)
		{
			Diag.error(e);
			return new RPCMessageList(request, RPCErrors.InternalError, e.getMessage());
		}
	}

	@Override
	public AnalysisCommand getCommand(String line)
	{
		String[] argv = line.split("\\s+");

		if (argv[0].equals("translate"))
		{
			return new TranslateCommandLSP(line);
		}

		return null;
	}

	@Override
	public HelpList getCommandHelp()
	{
		return new HelpList(TranslateCommandLSP.HELP);
	}
}
