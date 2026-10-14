package commands;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;

import com.fujitsu.vdmj.mapper.ClassMapper;
import com.fujitsu.vdmj.plugins.AnalysisCommand;
import com.fujitsu.vdmj.plugins.analyses.POPlugin;
import com.fujitsu.vdmj.plugins.analyses.TCPlugin;
import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import vdm2lean.lean.Inexpressible;
import vdm2lean.lean.LeanFile;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.LNNode;
import vdm2lean.ln.modules.LNModule;
import vdm2lean.ln.modules.LNModuleList;
import vdm2lean.ln.pog.ObligationTranslator;

public class TranslateCommand extends AnalysisCommand
{
    public final static String CMD = "translate";
    public final static String HELP = CMD + "[<directory>] - translate the specification to Lean";

    public TranslateCommand(String line)
    {
        super(line);

        if (!argv[0].equals(CMD))
        {
            throw new IllegalArgumentException("Usage: " + HELP);
        }
    }

    @Override
    public String run(String line)
    {
        try
        {
            File outdir = new File(argv.length > 1 ? argv[1] : "lean/Generated");
            outdir.mkdirs();

            TCPlugin tc = registry.getPlugin("TC");
            TCModuleList modules = tc.getTC();

            POPlugin po = registry.getPlugin("PO");
            ProofObligationList polist = po.getProofObligations();

            LNModuleList converted = ClassMapper.getInstance(LNNode.MAPPINGS).init().convert(modules);

            StringBuilder sb = new StringBuilder();

            for (LNModule module: converted)
            {
                LeanFile lean = module.toLean();

                for (ProofObligation ob: polist)
                {
                    if (module.name.toString().equals(ob.location.module))
                    {
                        lean.decls.add(ObligationTranslator.toLean(ob));
                    }
                }

                File target = new File(outdir, module.name + ".lean");

                PrintWriter out = new PrintWriter(new FileWriter(target));
                out.print(lean.toString());
                out.close();

                sb.append("Wrote ").append(target).append("\n");

                sb.append("  ").append(lean.ledger().size()).append(" not translated, ")
                  .append(lean.inexpressible().size()).append(" inexpressible\n");

                for (Unsupported u: lean.ledger())
                {
                    sb.append(" NOT TRANSLATED: ").append(u.reason())
                        .append("\n    ").append(u.vdmSource()).append("\n");
                }

                for (Inexpressible i: lean.inexpressible())
                {
                    sb.append("  INEXPRESSIBLE: ").append(i.reason())
                      .append("\n    ").append(i.vdmSource()).append("\n");
                }
            }

            return sb.toString();
        }
        catch (Throwable t)
        {
            t.printStackTrace();
            return "translate failed: " + t;
        }
    }
}
