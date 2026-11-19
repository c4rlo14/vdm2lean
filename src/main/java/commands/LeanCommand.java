package commands;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

import com.fujitsu.vdmj.plugins.AnalysisCommand;
import com.fujitsu.vdmj.plugins.analyses.POPlugin;
import com.fujitsu.vdmj.pog.ProofObligation;
import com.fujitsu.vdmj.pog.ProofObligationList;
import com.fujitsu.vdmj.tc.expressions.TCExpression;

/**
 * Dumps the proof obligations of the current specification to a text file.
 * This is a P0 exploration tool: it does not translate anything, it just shows
 * what the PO generator hands us, including the type checked expression tree.
 */
public class LeanCommand extends AnalysisCommand
{
	private final static String CMD = "podump";
	private final static String DEFAULT_FILE = "obligations.txt";
	private final static String SEPARATOR =
		"=========================================================";

	public final static String HELP = CMD + " [<file>] - dump proof obligations";

	public LeanCommand(String line)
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
		POPlugin po = registry.getPlugin("PO");
		ProofObligationList polist = po.getProofObligations();
		File output = new File(argv.length > 1 ? argv[1] : DEFAULT_FILE);

		try (PrintWriter out = new PrintWriter(output))
		{
			out.println("Proof obligations: " + polist.size());

			for (ProofObligation obligation: polist)
			{
				dump(out, obligation);
			}
		}
		catch (FileNotFoundException e)
		{
			return "Cannot write " + output + ": " + e.getMessage();
		}

		return "Wrote " + polist.size() + " obligations to " + output.getAbsolutePath();
	}

	/**
	 * One block per obligation. The interesting line is the last one: the PO is
	 * available as a type checked expression tree, not just as text.
	 */
	private void dump(PrintWriter out, ProofObligation obligation)
	{
		out.println();
		out.println(SEPARATOR);
		out.printf("PO #%d   %s   %s%n",
			obligation.number,
			obligation.kind.name(),
			obligation.name);
		out.printf("module %s, line %d   checkable=%b   status=%s%n",
			obligation.location.module,
			obligation.location.startLine,
			obligation.isCheckable,
			obligation.status);

		out.println("--- source ---");
		out.println(obligation.getSource());

		out.println("--- checked expression ---");
		TCExpression checked = obligation.getCheckedExpression();

		if (checked == null)
		{
			// Happens when isCheckable is false, or the PO itself failed to type check
			out.println("(none)");
		}
		else
		{
			out.println(checked.getClass().getSimpleName() + " :: " + checked);
		}
	}
}
