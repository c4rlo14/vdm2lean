package plugins;

import lsp.LSPHandler;
import rpc.RPCErrors;
import rpc.RPCMessageList;
import rpc.RPCRequest;
import workspace.Diag;
import workspace.PluginRegistry;

/**
 * The LSP handler for "slsp/v2lean" requests. It does nothing but look the plugin up
 * in the registry and delegate; the registration itself is in LeanPluginLSP.init().
 */
public class LeanHandler extends LSPHandler
{
	@Override
	public RPCMessageList request(RPCRequest request)
	{
		try
		{
			LeanPluginLSP plugin = PluginRegistry.getInstance().getPlugin("V2Lean");
			return plugin.analyse(request);
		}
		catch (Exception e)
		{
			Diag.error(e);
			return new RPCMessageList(request, RPCErrors.InternalError, e.getMessage());
		}
	}
}
