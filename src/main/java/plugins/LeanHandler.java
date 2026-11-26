package plugins;

import json.JSONObject;
import lsp.LSPHandler;
import rpc.RPCErrors;
import rpc.RPCHandler;
import rpc.RPCMessageList;
import rpc.RPCRequest;
import workspace.Diag;
import workspace.PluginRegistry;

/**
 * The LSP handler for Lean translation requests.
 * 
 * It holds "slsp/TR/translate", answers the requests whose languageId is "lean", and
 * passes the rest to the handler it displaced. The same class also serves "slsp/v2lean",
 * constructed with a null delegate. Registration is in LeanPluginLSP.init().
 */
public class LeanHandler extends LSPHandler
{
	private static final String LANGUAGE = "lean";

	final RPCHandler previous;

	public LeanHandler(RPCHandler previous)
	{
		this.previous = previous;
	}

	@Override
	public RPCMessageList request(RPCRequest request)
	{
		try
		{
			if (previous != null && !isLean(request))
			{
				return previous.request(request);
			}

			LeanPluginLSP plugin = PluginRegistry.getInstance().getPlugin("V2Lean");
			return plugin.analyse(request);
		}
		catch (Exception e)
		{
			Diag.error(e);
			return new RPCMessageList(request, RPCErrors.InternalError, e.getMessage());
		}
	}

	private boolean isLean(RPCRequest request)
	{
		JSONObject params = request.get("params");
		return params != null && LANGUAGE.equals(params.get("languageId"));
	}
}
