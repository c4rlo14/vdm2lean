package commands;

import java.io.File;

import com.fujitsu.vdmj.Settings;
import com.fujitsu.vdmj.lex.Dialect;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import dap.DAPMessageList;
import dap.DAPRequest;
import json.JSONObject;
import vdm2lean.LeanTranslator;
import vdmj.commands.AnalysisCommand;
import workspace.PluginRegistry;
import workspace.plugins.POPlugin;
import workspace.plugins.TCPlugin;

public class TranslateCommandLSP extends AnalysisCommand
{
    public final static String CMD = "translate";
    public final static String USAGE = "Usage: " + CMD + " [<directory>]";
    public final static String HELP = CMD + " [<directory>] - translate the specification into a Lean project";

    public TranslateCommandLSP(String line)
    {
        super(line);

        if (!argv[0].equals(CMD))
        {
            throw new IllegalArgumentException(USAGE);
        }
    }

    @Override
    public DAPMessageList run(DAPRequest request)
    {
        try
        {
            if (Settings.dialect != Dialect.VDM_SL)
            {
                return new DAPMessageList(request, false,
                    "translate only supports VDM-SL (the subset has no classes or objects)", null);
            }

            File outdir = new File(argv.length > 1 ? argv[1] : "lean");

            PluginRegistry reg = PluginRegistry.getInstance();

            TCPlugin tc = reg.getPlugin("TC");
            TCModuleList modules = tc.getTC();

            POPlugin po = reg.getPlugin("PO");
            ProofObligationList polist = (po == null) ? null : po.getProofObligations();

            String result = new LeanTranslator().translate(modules, polist, outdir);

            return new DAPMessageList(request, new JSONObject("result", result));
        }
        catch (Exception e)
        {
            return new DAPMessageList(request, false, "translate failed: " + e.getMessage(), null);
        }
    }

    @Override
    public boolean notWhenRunning()
    {
        return true;
    }
}
