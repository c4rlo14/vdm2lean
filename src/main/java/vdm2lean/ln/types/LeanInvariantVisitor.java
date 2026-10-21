package vdm2lean.ln.types;

import com.fujitsu.vdmj.tc.types.TCNamedType;
import com.fujitsu.vdmj.tc.types.TCNaturalOneType;
import com.fujitsu.vdmj.tc.types.TCNaturalType;
import com.fujitsu.vdmj.tc.types.TCSeq1Type;
import com.fujitsu.vdmj.tc.types.TCSeqType;
import com.fujitsu.vdmj.tc.types.TCSetType;
import com.fujitsu.vdmj.tc.types.TCType;
import com.fujitsu.vdmj.tc.types.visitors.TCTypeVisitor;

import vdm2lean.lean.LeanApp;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanBoundedQuantifier;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanVar;


/**
 * The invariant a VDM type induces on its own values, independently of any
 * declared inv clause. The visitor arguement is the name of the variable being
 * constrained; the result is null when the type induces nothing.
 */
public class LeanInvariantVisitor extends TCTypeVisitor<LeanExpr, String>
{
    private LeanExpr elementInvariant(TCType element, String var)
    {
        String bound = var + "1";
        LeanExpr inner = element.apply(this, bound);

        return inner == null
            ? null
            : new LeanBoundedQuantifier("\u2200", bound, new LeanVar(var), inner);
    }

    @Override
    public LeanExpr caseNaturalType(TCNaturalType node, String var)
    {
        return new LeanApp("Vdm.inv_nat", new LeanVar(var));
    }

    @Override
    public LeanExpr caseNaturalOneType(TCNaturalOneType node, String var)
    {
        return new LeanApp("Vdm.inv_nat1", new LeanVar(var));
    }

    @Override
    public LeanExpr caseSeqType(TCSeqType node, String var)
    {
        return elementInvariant(node.seqof, var);
    }

    @Override
    public LeanExpr caseSeq1Type(TCSeq1Type node, String var)
    {
        LeanExpr nonEmpty = new LeanApp("Vdm.inv_seq1", new LeanVar(var));
        LeanExpr elements = elementInvariant(node.seqof, var);

        return elements == null
            ? nonEmpty
            : new LeanBinary("\u2227", nonEmpty, elements);
    }

    @Override
    public LeanExpr caseSetType(TCSetType node, String var)
    {
        return elementInvariant(node.setof, var);
    }

    @Override
    public LeanExpr caseNamedType(TCNamedType node, String var)
    {
        return new LeanApp("inv_" + node.typename.getName(), new LeanVar(var));
    }

    @Override
    public LeanExpr caseType(TCType node, String var)
    {
        return null; // no induced invariant
    }
}
