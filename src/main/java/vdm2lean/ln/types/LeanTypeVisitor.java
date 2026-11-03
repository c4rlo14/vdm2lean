package vdm2lean.ln.types;

import com.fujitsu.vdmj.tc.types.TCBooleanType;
import com.fujitsu.vdmj.tc.types.TCCharacterType;
import com.fujitsu.vdmj.tc.types.TCIntegerType;
import com.fujitsu.vdmj.tc.types.TCMapType;
import com.fujitsu.vdmj.tc.types.TCNamedType;
import com.fujitsu.vdmj.tc.types.TCNaturalOneType;
import com.fujitsu.vdmj.tc.types.TCNaturalType;
import com.fujitsu.vdmj.tc.types.TCOptionalType;
import com.fujitsu.vdmj.tc.types.TCRationalType;
import com.fujitsu.vdmj.tc.types.TCRealType;
import com.fujitsu.vdmj.tc.types.TCRecordType;
import com.fujitsu.vdmj.tc.types.TCSeqType;
import com.fujitsu.vdmj.tc.types.TCSet1Type;
import com.fujitsu.vdmj.tc.types.TCSetType;
import com.fujitsu.vdmj.tc.types.TCTokenType;
import com.fujitsu.vdmj.tc.types.TCType;
import com.fujitsu.vdmj.tc.types.visitors.TCTypeVisitor;

import vdm2lean.lean.LeanName;
import vdm2lean.lean.LeanType;
import vdm2lean.lean.LeanTypeApp;
import vdm2lean.lean.LeanTypeConst;
import vdm2lean.lean.LeanUnsupportedType;
import vdm2lean.lean.Unsupported;


/**
 * TC type to Lean type.
 * 
 * The TCType hierarchy is deliberately not mirrored in LN classes: types are
 * read and never rewritten, so they do not need a tree of their own.
 */
public class LeanTypeVisitor extends TCTypeVisitor<LeanType, Object>
{
    private LeanType collection(String head, TCType element, Object arg)
    {
        LeanType lean = element.apply(this, arg);

        if (lean instanceof Unsupported)
        {
            return lean;
        }

        return new LeanTypeApp(head, lean);
    }

    // The whole integer chain lands on Int; nat and nat1 differ from int
    // only in the invariant the definition carries, not in the carrier.
    @Override
    public LeanType caseNaturalOneType(TCNaturalOneType node, Object arg)
    {
        return new LeanTypeConst("Int");
    }

    @Override
    public LeanType caseNaturalType(TCNaturalType node, Object arg)
    {
        return new LeanTypeConst("Int");
    }

    @Override
    public LeanType caseIntegerType(TCIntegerType node, Object arg)
    {
        return new LeanTypeConst("Int");
    }

    // rat and real both land on Rat; real is an approximation.
    @Override
    public LeanType caseRationalType(TCRationalType node, Object arg)
    {
        return new LeanTypeConst("Rat");
    }

    @Override
    public LeanType caseRealType(TCRealType node, Object arg)
    {
        return new LeanTypeConst("Rat");
    }

    @Override
    public LeanType caseBooleanType(TCBooleanType node, Object arg)
    {
        return new LeanTypeConst("Prop");
    }

    @Override
    public LeanType caseCharacterType(TCCharacterType node, Object arg)
    {
        return new LeanTypeConst("Char");
    }

    @Override
    public LeanType caseNamedType(TCNamedType node, Object arg)
    {
        return new LeanTypeConst(node.typename.getName());
    }

    @Override
    public LeanType caseSeqType(TCSeqType node, Object arg)
    {
        return collection("List", node.seqof, arg);
    }

    @Override
    public LeanType caseSetType(TCSetType node, Object arg)
    {
        return collection("Finset", node.setof, arg);
    }

    @Override
    public LeanType caseSet1Type(TCSet1Type node, Object arg)
    {
        return collection("Finset", node.setof, arg);
    }

    @Override
    public LeanType caseRecordType(TCRecordType node, Object arg)
    {
        return new LeanTypeConst(LeanName.of(node.name.getName()));
    }

    @Override
    public LeanType caseType(TCType node, Object arg)
    {
        return new LeanUnsupportedType(
            node.getClass().getSimpleName(),
            node + "  [" + node.location + "]");
    }

    @Override
    public LeanType caseMapType(TCMapType node, Object arg)
    {
        LeanType key = node.from.apply(this, arg);

        if (key instanceof Unsupported)
        {
            return key;
        }

        LeanType value = node.to.apply(this, arg);

        if (value instanceof Unsupported)
        {
            return value;
        }

        return new LeanTypeApp("Vdm.VMap", key, value);
    }

    @Override
    public LeanType caseTokenType(TCTokenType node, Object arg)
    {
        return new LeanTypeConst("Vdm.Token");
    }

    @Override
    public LeanType caseOptionalType(TCOptionalType node, Object arg)
    {
        return collection("Option", node.type, arg);
    }
}
