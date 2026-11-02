package vdm2lean;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import com.fujitsu.vdmj.mapper.ClassMapper;
import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import vdm2lean.lean.Absorbed;
import vdm2lean.lean.Inexpressible;
import vdm2lean.lean.LeanFile;
import vdm2lean.lean.Unsupported;
import vdm2lean.ln.LNNode;
import vdm2lean.ln.modules.LNModule;
import vdm2lean.ln.modules.LNModuleList;
import vdm2lean.ln.passes.Environment;
import vdm2lean.ln.passes.Order;
import vdm2lean.ln.passes.Resolve;
import vdm2lean.ln.pog.ObligationTranslator;

public class LeanTranslator
{
	/** The files written by the last call to translate(). */
	public final List<File> written = new ArrayList<File>();

	/** Everything the translator could not translate, across all modules. */
	public final List<Unsupported> ledger = new ArrayList<Unsupported>();

	/** Everything that has no Lean counterpart by construction, across all modules. */
	public final List<Inexpressible> inexpressible = new ArrayList<Inexpressible>();

	/** Everything that Lean's own checker requires somewhere else. */
	public final List<Absorbed> absorbed = new ArrayList<Absorbed>();

	/**
	 * Translate every module in the list, writing one .lean file per module into outdir,
	 * and return a human readable report. The obligation list may be null, in which case
	 * only the definitions are translated.
	 */
	public String translate(TCModuleList modules, ProofObligationList polist, File outdir) throws Exception
	{
		written.clear();
		ledger.clear();
		inexpressible.clear();
		absorbed.clear();

		outdir.mkdirs();

		StringBuilder sb = new StringBuilder();

		if (polist == null)
		{
			sb.append("Proof obligations are not available in this session: "
				+ "only definitions were translated.\n");
		}

		LNModuleList converted;

		try
		{
			converted = ClassMapper.getInstance(LNNode.MAPPINGS).init().convert(modules);
		}
		catch (Exception e)
		{
			sb.append("Nothing was translated: the type-checked tree could not be "
				+ "converted.\n  ").append(e.getMessage()).append("\n")
			  .append("  A definition kind with no line in ").append(LNNode.MAPPINGS)
			  .append("  causes this.\n");

			return sb.toString();
		}

		for (LNModule module: converted)
		{
			LeanFile lean = module.toLean();

			Resolve.prune(lean.decls);
			Order.sort(lean.decls);

			if (polist != null)
			{
				Environment env = new Environment(lean.decls);

				for (ProofObligation ob: polist)
				{
					if (module.name.toString().equals(ob.location.module))
					{
						lean.decls.add(ObligationTranslator.toLean(ob, env));
					}
				}

				Resolve.prune(lean.decls);
			}

			File target = new File(outdir, module.name + ".lean");

			PrintWriter out = new PrintWriter(new FileWriter(target));
			out.print(lean.toString());
			out.close();

			written.add(target);
			ledger.addAll(lean.ledger());
			inexpressible.addAll(lean.inexpressible());
			absorbed.addAll(lean.absorbed());

			sb.append("Wrote ").append(target).append("\n");

			sb.append("  ").append(lean.ledger().size()).append(" not translated, ")
			  .append(lean.inexpressible().size()).append(" inexpressible, ")
			  .append(lean.absorbed().size()).append(" absorbed\n");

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

			for (Absorbed i: lean.absorbed())
			{
				sb.append("  ABSORBED: ").append(i.reason())
				  .append("\n    ").append(i.vdmSource()).append("\n");
			}
		}

		return sb.toString();
	}
}
