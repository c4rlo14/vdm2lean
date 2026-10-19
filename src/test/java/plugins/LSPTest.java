package plugins;

import static org.junit.Assert.assertNull;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;

import com.fujitsu.vdmj.Settings;
import com.fujitsu.vdmj.lex.Dialect;

import json.JSONObject;
import json.JSONWriter;
import rpc.RPCMessageList;
import rpc.RPCRequest;
import workspace.Diag;
import workspace.plugins.DAPPlugin;
import workspace.plugins.LSPPlugin;

abstract public class LSPTest
{
	protected LSPPlugin lspManager = null;
	protected DAPPlugin dapManager = null;
	protected JSONObject initializeResult = null;

	static
	{
		Diag.init(false);
		System.setProperty("lsp.noIgnoreWarnings", "true");
	}

	protected void setupWorkspace(Dialect dialect)
	{
		Settings.dialect = dialect;
		LSPPlugin.reset();
		DAPPlugin.reset();
		lspManager = LSPPlugin.getInstance();
		dapManager = DAPPlugin.getInstance();
	}

	protected File workspaceWith(String... corpusFiles) throws IOException
	{
		File ws = Files.createTempDirectory("vdm2lean-ws").toFile();

		for (String name: corpusFiles)
		{
			Files.copy(new File("corpus", name).toPath(), new File(ws, name).toPath());
		}

		return ws;
	}

	protected RPCMessageList initialize(File root, JSONObject capabilities) throws Exception
	{
		RPCMessageList result = lspManager.lspInitialize(
			RPCRequest.create("initialize", null),
			new JSONObject(),
			root.getAbsoluteFile(),
			capabilities);

		assertNull("initialize returned an error", result.get(0).get("error"));

		initializeResult = result.get(0);

		return lspManager.afterChangeWatchedFiles(null, 1, null);
	}

	protected void dump(JSONObject obj) throws IOException
	{
		PrintWriter pw = new PrintWriter(System.out);
		JSONWriter writer = new JSONWriter(pw);
		writer.writeObject(obj);
		pw.println();
		writer.flush();
	}

	protected void deleteAll(File dir)
	{
		File[] files = dir.listFiles();

		if (files != null)
		{
			for (File f: files)
			{
				if (f.isDirectory())
				{
					deleteAll(f);
				}
				else
				{
					f.delete();
				}
			}
		}

		dir.delete();
	}
}
