/*******************************************************************************
 *	Copyright (c) 2020 Leo Freitas.
 ******************************************************************************/

package vdm2lean.tr.types.visitors;

import vdm2lean.tr.types.TRBasicType;
import vdm2lean.tr.types.TRBracketType;
import vdm2lean.tr.types.TRField;
import vdm2lean.tr.types.TRFunctionType;
import vdm2lean.tr.types.TRInvariantType;
import vdm2lean.tr.types.TRMapType;
import vdm2lean.tr.types.TRNamedType;
import vdm2lean.tr.types.TROptionalType;
import vdm2lean.tr.types.TRParameterType;
import vdm2lean.tr.types.TRProductType;
import vdm2lean.tr.types.TRQuoteType;
import vdm2lean.tr.types.TRRecordType;
import vdm2lean.tr.types.TRSeqType;
import vdm2lean.tr.types.TRSetType;
import vdm2lean.tr.types.TRTokenType;
import vdm2lean.tr.types.TRType;
import vdm2lean.tr.types.TRUnionType;
import vdm2lean.tr.types.TRUnknownType;
import vdm2lean.tr.types.TROperationType;
import vdm2lean.tr.types.TRVoidType;

/**
 * The base type for all TRType visitors. All methods, by default, call
 * the abstract caseType method, via the various intermediate default
 * methods for their parent types.
 */
public abstract class TRTypeVisitor<R, S>
{
 	abstract public R caseType(TRType node, S arg);

 	public R caseBasicType(TRBasicType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseFunctionType(TRFunctionType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseInvariantType(TRInvariantType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseMapType(TRMapType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseNamedType(TRNamedType node, S arg)
	{
		return caseInvariantType(node, arg);
	}

 	public R caseOptionalType(TROptionalType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseProductType(TRProductType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseQuoteType(TRQuoteType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseRecordType(TRRecordType node, S arg)
	{
		return caseInvariantType(node, arg);
	}

 	public R caseSeqType(TRSeqType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseSetType(TRSetType node, S arg)
	{
		return caseType(node, arg);
	}

 	public R caseUnknownType(TRUnknownType node, S arg)
	{
		return caseType(node, arg);
	}

	public R caseField(TRField node, S arg)
	{
		return caseType(node, arg);
	}

    public R caseUnionType(TRUnionType node, S arg) {
        return caseType(node, arg);
    }

    public R caseBracketType(TRBracketType node, S arg) {
        return caseType(node, arg);
    }

    public R caseTokenType(TRTokenType node, S arg) {
        return caseBasicType(node, arg);
    }

    public R caseParameterType(TRParameterType node, S arg) {
        return caseType(node, arg);
    }

	public R caseOperationType(TROperationType node, S arg) {
        return caseType(node, arg);
    }

	public R caseVoidType(TRVoidType node, S arg) {
        return caseType(node, arg);
    }

}
