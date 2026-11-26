package plugins;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.file.Files;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.fujitsu.vdmj.lex.Dialect;

import json.JSONArray;
import json.JSONObject;
import lsp.lspx.TranslateHandler;
import rpc.RPCDispatcher;
import rpc.RPCHandler;
import rpc.RPCMessageList;
import rpc.RPCRequest;
import rpc.RPCResponse;

public class LeanLSPTest extends LSPTest
{
	@Before
	public void setUp()
	{
		System.clearProperty("lspx.plugins");
	}

	@After
	public void tearDown()
	{
		System.clearProperty("lspx.plugins");
	}

	@Test
	public void testTranslateProvider() throws Exception
	{
		final String LANGUAGE_LEAN = "lean";

		System.setProperty("lspx.plugins", "plugins.LeanPluginLSP");
		setupWorkspace(Dialect.VDM_SL);

		File ws = workspaceWith("Slice0.vdmsl");

		initialize(ws, new JSONObject(
			"experimental", new JSONObject(
				"translateProvider", true,
				"proofObligationGeneration", true)));

		JSONArray languages = initializeResult.getPath(
			"result.capabilities.experimental.translateProvider.languages"
		);

		assertNotNull("no translateProvider capability at all", languages);

		boolean found = false;

		for (Object language: languages)
		{
			if (LANGUAGE_LEAN.equals(((JSONObject)language).get("name")))
			{
				found = true;
			}
		}

		assertTrue("lean is not among" + languages, found);

		File out = Files.createTempDirectory("vdm2lean-lsp").toFile();
		File source = new File(ws, "Slice0.vdmsl");

		RPCRequest request = RPCRequest.create(125L, "slsp/TR/translate",
			new JSONObject(
				"uri", source.toURI().toString(),
				"languageId", "lean",
				"saveUri", out.toURI().toString()
			)
		);

		RPCMessageList response = RPCDispatcher.getInstance().dispatch(request);

		assertFalse("the dispatcher found no handler for slsp/TR/translate", response.isEmpty());

		for (JSONObject message: response)
		{
			dump(message);
			assertNull("an error came back", message.get("error"));
		}

		File slice0 = new File(out, "Generated/Slice0.lean");
		assertTrue("Slice0.lean was not written", slice0.isFile());

		deleteAll(out);
		deleteAll(ws);
	}

	@Test
	public void testTranslateWithObligations() throws Exception
	{
		System.setProperty("lspx.plugins", "plugins.LeanPluginLSP");
		setupWorkspace(Dialect.VDM_SL);

		File ws = workspaceWith("Slice0.vdmsl");
		RPCMessageList notify = initialize(ws, new JSONObject(
			"experimental", new JSONObject(
				"translate", true,
				"proofObligationGeneration", true)));

		for (JSONObject message: notify)
		{
			dump(message);
		}

		File out = Files.createTempDirectory("vdm2lean-lsp").toFile();

		RPCRequest request = RPCRequest.create(123L, "slsp/v2lean",
			new JSONObject(
				"uri", null,
				"languageId", "lean",
				"saveUri", out.toURI().toString()));

		RPCMessageList response = new LeanHandler(null).request(request);

		assertEquals("one response expected", 1, response.size());
		dump(response.get(0));
		assertNull("handler returned an error", response.get(0).get("error"));
		assertEquals("saveUri echoed", out.toURI().toString(),
			response.get(0).getPath("result.uri"));

		File slice0 = new File(out, "Generated/Slice0.lean");
		assertTrue("Slice0.lean was not written", slice0.isFile());

		String text = Files.readString(slice0.toPath());
		assertTrue("no abbrev in output:\n" + text, text.contains("abbrev T := Int"));
		assertTrue("no inv_T in output:\n" + text, text.contains("def inv_T"));
		assertTrue("no obligation theorem in output:\n" + text, text.contains("theorem po"));

		for (String path: new String[] {
			"lakefile.toml", "lean-toolchain", "lake-manifest.json",
			"Vdm.lean", "Vdm/Attr.lean", "Vdm/Prelude.lean", "README.md" })
		{
			assertTrue(path + " was not scaffolded", new File(out, path).isFile());
		}

		String prelude = Files.readString(new File(out, "Vdm/Prelude.lean").toPath());
		assertTrue("the scaffolded prelude is not the library:\n" + prelude,
			prelude.contains("def hd") && prelude.contains("structure VMap"));

		deleteAll(out);
	}

	@Test
	public void testTranslateWithoutObligations() throws Exception
	{
		System.setProperty("lspx.plugins", "plugins.LeanPluginLSP");
		setupWorkspace(Dialect.VDM_SL);

		File ws = workspaceWith("Slice0.vdmsl");
		initialize(ws, new JSONObject(
			"experimental", new JSONObject("translate", true)));

		File out = Files.createTempDirectory("vdm2lean-lsp").toFile();

		RPCRequest request = RPCRequest.create(124L, "slsp/v2lean",
			new JSONObject(
				"uri", null,
				"languageId", "lean",
				"saveUri", out.toURI().toString()));

		RPCMessageList response = new LeanHandler(null).request(request);

		assertEquals("one response expected", 1, response.size());
		dump(response.get(0));
		assertNull("handler returned an error", response.get(0).get("error"));

		File slice0 = new File(out, "Generated/Slice0.lean");
		assertTrue("Slice0.lean was not written", slice0.isFile());

		String text = Files.readString(slice0.toPath());
		assertTrue("no abbrev in output:\n" + text, text.contains("abbrev T := Int"));
		assertFalse("a theorem appeared without the PO capability:\n" + text,
			text.contains("theorem po"));

		String report = response.get(0).getPath("result.report");
		assertTrue("the degraded mode was not reported: " + report,
			report.contains("not available"));

		deleteAll(out);
		deleteAll(ws);
	}

	@Test
	public void testScaffoldDoesNotOverwrite() throws Exception
	{
		System.setProperty("lspx.plugins", "plugins.LeanPluginLSP");
		setupWorkspace(Dialect.VDM_SL);

		File ws = workspaceWith("Slice0.vdmsl");
		initialize(ws, new JSONObject(
			"experimental", new JSONObject("translate", true)));

		File out = Files.createTempDirectory("vdm2lean-lsp").toFile();

		File lakefile = new File(out, "lakefile.toml");
		Files.writeString(lakefile.toPath(), "name = \"mine\"\n");

		File prelude = new File(out, "Vdm/Prelude.lean");
		prelude.getParentFile().mkdirs();
		Files.writeString(prelude.toPath(), "-- mine\n");

		RPCRequest request = RPCRequest.create(126L, "slsp/v2lean",
			new JSONObject(
				"uri", null,
				"languageId", "lean",
				"saveUri", out.toURI().toString()));

		RPCMessageList response = new LeanHandler(null).request(request);
		assertNull("handler returned an error", response.get(0).get("error"));

		assertEquals("the lakefile was overwritten",
			"name = \"mine\"\n", Files.readString(lakefile.toPath()));
		assertEquals("the support library was overwritten",
			"-- mine\n", Files.readString(prelude.toPath()));

		assertTrue("the module was not written",
			new File(out, "Generated/Slice0.lean").isFile());

		deleteAll(out);
		deleteAll(ws);
	}

	@Test
	public void testEventFallbackStillWorks() throws Exception
	{
		System.setProperty("lspx.plugins", "plugins.LeanPluginLSP");
		setupWorkspace(Dialect.VDM_SL);

		File ws = workspaceWith("Slice0.vdmsl");
		initialize(ws, new JSONObject(
			"experimental", new JSONObject(
				"translateProvider", true,
				"proofObligationGeneration", true)));

		File out = Files.createTempDirectory("vdm2lean-lsp").toFile();
		File source = new File(ws, "Slice0.vdmsl");

		RPCRequest request = RPCRequest.create(128L, "slsp/TR/translate",
			new JSONObject(
				"uri", source.toURI().toString(),
				"languageId", "lean",
				"saveUri", out.toURI().toString()));

		RPCMessageList response = new TranslateHandler().request(request);

		assertFalse("the event was not handled", response.isEmpty());

		for (JSONObject message: response)
		{
			assertNull("an error came back", message.get("error"));
		}

		assertTrue("Slice0.lean was not written",
			new File(out, "Generated/Slice0.lean").isFile());

		deleteAll(out);
		deleteAll(ws);
	}

	@Test
	public void testNonLeanIsDelegated() throws Exception
	{
		final RPCRequest[] delegated = { null };

		RPCHandler spy = new RPCHandler()
		{
			@Override
			public RPCMessageList request(RPCRequest request)
			{
				delegated[0] = request;
				return new RPCMessageList();
			}

			@Override
			public void response(RPCResponse message)
			{
				// Not used by this test
			}
		};

		File out = Files.createTempDirectory("vdm2lean-lsp").toFile();

		RPCRequest request = RPCRequest.create(127L, "slsp/TR/translate",
			new JSONObject(
				"uri", null,
				"languageId", "latex",
				"saveUri", out.toURI().toString()));

		RPCMessageList response = new LeanHandler(spy).request(request);

		assertTrue("latex did not reach the previous handler", delegated[0] == request);
		assertTrue("a response was invented instead of delegated", response.isEmpty());
		assertFalse("something was written for a language that is not lean",
			new File(out, "Generated").exists());

		deleteAll(out);
	}

	@Test
	public void testHandlerDoesNotChainOntoItself() throws Exception
	{
		System.setProperty("lspx.plugins", "plugins.LeanPluginLSP");
		setupWorkspace(Dialect.VDM_SL);

		File ws = workspaceWith("Slice0.vdmsl");
		initialize(ws, new JSONObject("experimental", new JSONObject("translate", true)));

		// A second server lifecycle in the same JVM. TRPlugin re-registers its own handler
		// first, so ours is rebuilt, and it must wrap that one rather than our previous self.
		setupWorkspace(Dialect.VDM_SL);
		initialize(ws, new JSONObject("experimental", new JSONObject("translate", true)));

		RPCHandler registered = RPCDispatcher.getInstance().getHandler(
				RPCRequest.notification("slsp/TR/translate", null));

		assertTrue("lean does not hold the translate method: " + registered,
			registered instanceof LeanHandler);

		assertFalse("the handler chain grew on re-initialisation",
			((LeanHandler)registered).previous instanceof LeanHandler);

		deleteAll(ws);
	}
}
