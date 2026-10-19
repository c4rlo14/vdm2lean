package plugins;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.file.Files;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.fujitsu.vdmj.lex.Dialect;

import json.JSONObject;
import rpc.RPCMessageList;
import rpc.RPCRequest;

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

		RPCMessageList response = new LeanHandler().request(request);

		assertEquals("one response expected", 1, response.size());
		dump(response.get(0));
		assertNull("handler returned an error", response.get(0).get("error"));
		assertEquals("saveUri echoed", out.toURI().toString(),
			response.get(0).getPath("result.uri"));

		File slice0 = new File(out, "Slice0.lean");
		assertTrue("Slice0.lean was not written", slice0.isFile());

		String text = Files.readString(slice0.toPath());
		assertTrue("no abbrev in output:\n" + text, text.contains("abbrev T := Int"));
		assertTrue("no inv_T in output:\n" + text, text.contains("def inv_T"));
		assertTrue("no obligation theorem in output:\n" + text, text.contains("theorem po"));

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

		RPCMessageList response = new LeanHandler().request(request);

		assertEquals("one response expected", 1, response.size());
		dump(response.get(0));
		assertNull("handler returned an error", response.get(0).get("error"));

		File slice0 = new File(out, "Slice0.lean");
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
}
