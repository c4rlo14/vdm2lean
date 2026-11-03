package vdm2lean.ln.types;

import com.fujitsu.vdmj.tc.types.TCMapType;
import com.fujitsu.vdmj.tc.types.TCNamedType;
import com.fujitsu.vdmj.tc.types.TCNaturalOneType;
import com.fujitsu.vdmj.tc.types.TCNaturalType;
import com.fujitsu.vdmj.tc.types.TCOptionalType;
import com.fujitsu.vdmj.tc.types.TCRecordType;
import com.fujitsu.vdmj.tc.types.TCSeq1Type;
import com.fujitsu.vdmj.tc.types.TCSeqType;
import com.fujitsu.vdmj.tc.types.TCSet1Type;
import com.fujitsu.vdmj.tc.types.TCSetType;
import com.fujitsu.vdmj.tc.types.TCType;
import com.fujitsu.vdmj.tc.types.visitors.TCTypeVisitor;

import vdm2lean.lean.LeanApp;
import vdm2lean.lean.LeanBinary;
import vdm2lean.lean.LeanBoundedQuantifier;
import vdm2lean.lean.LeanExpr;
import vdm2lean.lean.LeanField;


/**
 * The invariant a VDM type induces on its own values, independently of any
 * declared inv clause. The visitor arguement is the name of the variable being
 * constrained; the result is null when the type induces nothing.
 */
public class LeanInvariantVisitor extends TCTypeVisitor<LeanExpr, InvariantSubject>
{
    private LeanExpr elementInvariant(TCType element, InvariantSubject subject)
    {
        InvariantSubject bound = subject.element();
        LeanExpr inner = element.apply(this, bound);

        return inner == null
            ? null
            : new LeanBoundedQuantifier("\u2200", bound.stem, subject.term, inner);
    }

    @Override
    public LeanExpr caseNaturalType(TCNaturalType node, InvariantSubject subject)
    {
        return new LeanApp("Vdm.inv_nat", subject.term);
    }

    @Override
    public LeanExpr caseNaturalOneType(TCNaturalOneType node, InvariantSubject subject)
    {
        return new LeanApp("Vdm.inv_nat1", subject.term);
    }

    @Override
    public LeanExpr caseSeqType(TCSeqType node, InvariantSubject subject)
    {
        return elementInvariant(node.seqof, subject);
    }

    @Override
    public LeanExpr caseSeq1Type(TCSeq1Type node, InvariantSubject subject)
    {
        LeanExpr nonEmpty = new LeanApp("Vdm.inv_seq1", subject.term);
        LeanExpr elements = elementInvariant(node.seqof, subject);

        return elements == null
            ? nonEmpty
            : new LeanBinary("\u2227", nonEmpty, elements);
    }

    @Override
    public LeanExpr caseSetType(TCSetType node, InvariantSubject subject)
    {
        return elementInvariant(node.setof, subject);
    }

    @Override
    public LeanExpr caseSet1Type(TCSet1Type node, InvariantSubject subject)
    {
        LeanExpr nonEmpty = new LeanApp("Vdm.inv_set1", subject.term);
        LeanExpr elements = elementInvariant(node.setof, subject);

        return elements == null
            ? nonEmpty
            : new LeanBinary("\u2227", nonEmpty, elements);
    }

    @Override
    public LeanExpr caseNamedType(TCNamedType node, InvariantSubject subject)
    {
        return new LeanApp("inv_" + node.typename.getName(), subject.term);
    }

    @Override
    public LeanExpr caseRecordType(TCRecordType node, InvariantSubject subject)
    {
        return new LeanApp("inv_" + node.name.getName(), subject.term);
    }

    @Override
    public LeanExpr caseType(TCType node, InvariantSubject subject)
    {
        return null; // no induced invariant
    }

    @Override
    public LeanExpr caseMapType(TCMapType node, InvariantSubject subject)
    {
        InvariantSubject key = subject.element();

        LeanExpr keyInv = node.from.apply(this, key);

        LeanExpr valueInv = node.to.apply(this, new InvariantSubject(
            new LeanApp(new LeanField(subject.term, "get"), key.term), key.stem
        ));

        LeanExpr inner;

        if (keyInv == null)
        {
            inner = valueInv;
        }
        else if (valueInv == null)
        {
            inner = keyInv;
        }
        else
        {
            inner = new LeanBinary("\u2227", keyInv, valueInv);
        }

        return inner == null
            ? null
            : new LeanBoundedQuantifier("\u2200", key.stem, new LeanField(subject.term, "dom"), inner);
    }

    @Override
    public LeanExpr caseOptionalType(TCOptionalType node, InvariantSubject subject)
    {
        return elementInvariant(node.type, subject);
    }
}
