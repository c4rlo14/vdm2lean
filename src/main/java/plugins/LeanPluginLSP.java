package plugins;

import java.io.File;

import com.fujitsu.vdmj.Settings;
import com.fujitsu.vdmj.lex.Dialect;
import com.fujitsu.vdmj.plugins.HelpList;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import commands.TranslateCommandLSP;
import json.JSONArray;
import json.JSONObject;
import lsp.Utils;
import rpc.RPCErrors;
import rpc.RPCHandler;
import rpc.RPCMessageList;
import rpc.RPCRequest;
import vdm2lean.LeanTranslator;
import vdmj.commands.AnalysisCommand;
import workspace.Diag;
import workspace.EventListener;
import workspace.PluginRegistry;
import workspace.events.LSPEvent;
import workspace.events.UnknownTranslationEvent;
import workspace.plugins.AnalysisPlugin;
import workspace.plugins.POPlugin;
import workspace.plugins.TCPlugin;

public class LeanPluginLSP extends AnalysisPlugin implements EventListener
{
	/** The languageId this plugin answers to in the client's Translate menu */
	private static final String LANGUAGE = "lean";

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
		eventhub.register(UnknownTranslationEvent.class, this);

		RPCHandler previous = lspDispatcher.getHandler(
			RPCRequest.notification("slsp/TR/translate", null));

		if (!(previous instanceof LeanHandler))
		{
			lspDispatcher.register(new LeanHandler(previous), "slsp/TR/translate");
		}

		lspDispatcher.register(new LeanHandler(null), "slsp/v2lean");
	}

	@Override
	public void setLSPCapabilities(JSONObject capabilities)
	{
		JSONObject experimental = capabilities.get("experimental");
		JSONObject provider = experimental.get("translateProvider");

		if (provider == null)
		{
			Diag.error("No translateProvider capability to add %s to", LANGUAGE);
			return;
		}

		JSONArray languages = provider.get("languages");
		languages.add(new JSONObject("name", LANGUAGE, "description", "VDM to Lean 4"));
	}

	@Override
	public RPCMessageList handleEvent(LSPEvent event) throws Exception
	{
		if (event instanceof UnknownTranslationEvent)
		{
			UnknownTranslationEvent translation = (UnknownTranslationEvent)event;

			if (LANGUAGE.equals(translation.languageId))
			{
				return analyse(event.request);
			}
		}

		return new RPCMessageList();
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

		if (argv[0].equals("lean"))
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
