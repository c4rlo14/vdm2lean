package commands;

import java.io.File;

import com.fujitsu.vdmj.Settings;
import com.fujitsu.vdmj.lex.Dialect;
import com.fujitsu.vdmj.plugins.AnalysisCommand;
import com.fujitsu.vdmj.plugins.analyses.POPlugin;
import com.fujitsu.vdmj.plugins.analyses.TCPlugin;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import vdm2lean.LeanTranslator;

public class TranslateCommand extends AnalysisCommand
{
    public final static String CMD = "translate";
    public final static String USAGE = "Usage: " + CMD + " [<directory>]";
    public final static String HELP = CMD + " [<directory>] - translate the specification into a Lean project";

    public TranslateCommand(String line)
    {
        super(line);

        if (!argv[0].equals(CMD))
        {
            throw new IllegalArgumentException(USAGE);
        }
    }

    @Override
    public String run(String line)
    {
        try
        {
            if (Settings.dialect != Dialect.VDM_SL)
            {
                return "translate only supports VDM-SL (the subset has no classes or objects)";
            }

            File outdir = new File(argv.length > 1 ? argv[1] : "lean");

            TCPlugin tc = registry.getPlugin("TC");
            TCModuleList modules = tc.getTC();

            POPlugin po = registry.getPlugin("PO");
            ProofObligationList polist = po.getProofObligations();

            return new LeanTranslator().translate(modules, polist, outdir);
        }
        catch (Throwable t)
        {
            t.printStackTrace();
            return "translate failed: " + t;
        }
    }
}
