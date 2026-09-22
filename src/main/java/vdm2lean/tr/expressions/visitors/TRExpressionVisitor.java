/*******************************************************************************
 *	Copyright (c) 2020 Leo Freitas.
 ******************************************************************************/

package vdm2lean.tr.expressions.visitors;

import vdm2lean.tr.annotations.TRAnnotatedExpression;
import vdm2lean.tr.expressions.TRAbstractCompExpression;
import vdm2lean.tr.expressions.TRApplyExpression;
import vdm2lean.tr.expressions.TRBinaryExpression;
import vdm2lean.tr.expressions.TRBoundedExpression;
import vdm2lean.tr.expressions.TRCaseAlternative;
import vdm2lean.tr.expressions.TRCasesExpression;
import vdm2lean.tr.expressions.TRElseIfExpression;
import vdm2lean.tr.expressions.TREnumeratedExpression;
import vdm2lean.tr.expressions.TRExpression;
import vdm2lean.tr.expressions.TRFieldExpression;
import vdm2lean.tr.expressions.TRFieldNumberExpression;
import vdm2lean.tr.expressions.TRFunctionInstantiationExpression;
import vdm2lean.tr.expressions.TRIfExpression;
import vdm2lean.tr.expressions.TRIotaExpression;
import vdm2lean.tr.expressions.TRIsExpression;
import vdm2lean.tr.expressions.TRLambdaExpression;
import vdm2lean.tr.expressions.TRLetBeStExpression;
import vdm2lean.tr.expressions.TRLetDefExpression;
import vdm2lean.tr.expressions.TRLiteralExpression;
import vdm2lean.tr.expressions.TRMapCompExpression;
import vdm2lean.tr.expressions.TRMapEnumExpression;
import vdm2lean.tr.expressions.TRMapletExpression;
import vdm2lean.tr.expressions.TRMkBasicExpression;
import vdm2lean.tr.expressions.TRMkTypeExpression;
import vdm2lean.tr.expressions.TRMuExpression;
import vdm2lean.tr.expressions.TRNarrowExpression;
import vdm2lean.tr.expressions.TRNilExpression;
import vdm2lean.tr.expressions.TRNotYetSpecifiedExpression;
import vdm2lean.tr.expressions.TRPreExpression;
import vdm2lean.tr.expressions.TRRecordModifier;
import vdm2lean.tr.expressions.TRSeqCompExpression;
import vdm2lean.tr.expressions.TRSeqEnumExpression;
import vdm2lean.tr.expressions.TRSetCompExpression;
import vdm2lean.tr.expressions.TRSetEnumExpression;
import vdm2lean.tr.expressions.TRSetRangeExpression;
import vdm2lean.tr.expressions.TRStateInitExpression;
import vdm2lean.tr.expressions.TRSubseqExpression;
import vdm2lean.tr.expressions.TRTupleExpression;
import vdm2lean.tr.expressions.TRUnaryExpression;
import vdm2lean.tr.expressions.TRUndefinedExpression;
import vdm2lean.tr.expressions.TRVDMLocalDefinitionListExpression;
import vdm2lean.tr.expressions.TRVDMTestExpression;
import vdm2lean.tr.expressions.TRVariableExpression;
import vdm2lean.tr.statements.TRAssignmentStatement;
import vdm2lean.tr.statements.TRBlockStatement;
import vdm2lean.tr.statements.TRFieldDesignator;
import vdm2lean.tr.statements.TRIdentifierDesignator;
import vdm2lean.tr.statements.TRStateDesignator;
import vdm2lean.tr.statements.TRStatement;
import vdm2lean.tr.expressions.TRPreOpExpression;
import vdm2lean.tr.expressions.TRPostOpExpression;

/**
 * The base type for all TRExpression visitors. All methods, by default, call
 * the abstract caseExpression method, via the various intermediate default
 * methods for their parent types.
 */
public abstract class TRExpressionVisitor<R, S>
{
 	abstract public R caseExpression(TRExpression node, S arg);

 	public R caseApplyExpression(TRApplyExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseBinaryExpression(TRBinaryExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseBoundedExpression(TRBoundedExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

	public R caseCasesExpression(TRCasesExpression node, S arg) {
		return caseExpression(node, arg);
	}

    public R caseCaseAlternative(TRCaseAlternative node, S arg) {
        return caseExpression(node, arg);
    }

 	public R caseEnumeratedExpression(TREnumeratedExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseFieldExpression(TRFieldExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseFieldNumberExpression(TRFieldNumberExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseIfExpression(TRIfExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

	public R caseElseIfExpression(TRElseIfExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseIotaExpression(TRIotaExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseIsExpression(TRIsExpression node, S arg)
	{
		return caseVDMTestExpression(node, arg);
	}

 	public R caseLambdaExpression(TRLambdaExpression node, S arg)
	{
		return caseVDMLocalDefinitionListExpression(node, arg);
	}

 	public R caseLetDefExpression(TRLetDefExpression node, S arg)
	{
		return caseVDMLocalDefinitionListExpression(node, arg);
	}

 	public R caseLiteralExpression(TRLiteralExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseMapEnumExpression(TRMapEnumExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseMapletExpression(TRMapletExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseMkTypeExpression(TRMkTypeExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseMuExpression(TRMuExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseNarrowExpression(TRNarrowExpression node, S arg)
	{
		return caseVDMTestExpression(node, arg);
	}

 	public R caseNilExpression(TRNilExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseNotYetSpecifiedExpression(TRNotYetSpecifiedExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseRecordModifier(TRRecordModifier node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseSeqCompExpression(TRSeqCompExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseSeqEnumExpression(TRSeqEnumExpression node, S arg)
	{
		return caseEnumeratedExpression(node, arg);
	}

 	public R caseSetCompExpression(TRSetCompExpression node, S arg)
	{
		return caseCompExpression(node, arg);
	}

 	public R caseSetEnumExpression(TRSetEnumExpression node, S arg)
	{
		return caseEnumeratedExpression(node, arg);
	}

 	public R caseSetRangeExpression(TRSetRangeExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseSubseqExpression(TRSubseqExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseTupleExpression(TRTupleExpression node, S arg)
	{
		return caseEnumeratedExpression(node, arg);
	}

 	public R caseUnaryExpression(TRUnaryExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseVariableExpression(TRVariableExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

	public R caseCompExpression(TRAbstractCompExpression node, S arg)
	{
		return caseExpression(node, arg);
	}


 	public R caseVDMLocalDefinitionListExpression(TRVDMLocalDefinitionListExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

 	public R caseVDMTestExpression(TRVDMTestExpression node, S arg)
	{
		return caseExpression(node, arg);
	}

    public R casePreExpression(TRPreExpression node, S args) {
        return caseExpression(node, args);
    }

    public R caseLetBeStExpression(TRLetBeStExpression node, S arg) {
        return caseVDMLocalDefinitionListExpression(node, arg);
    }

    public R caseMapCompExpression(TRMapCompExpression node, S arg) {
        return caseCompExpression(node, arg);
    }

	public R caseFunctionInstantiationExpression(TRFunctionInstantiationExpression node, S arg) {
		return caseExpression(node, arg);
	}

    public R caseAnnotatedExpression(TRAnnotatedExpression node, S arg) {
        return caseExpression(node, arg);
    }

    public R caseMkBasicExpression(TRMkBasicExpression node, S arg) {
        return caseExpression(node, arg);
    }

    public R createStateInitExpression(TRStateInitExpression node, S arg) {
        return caseExpression(node, arg);
    }

	public R casePreOpExpression(TRPreOpExpression node, S arg) {
		return caseExpression(node, arg);
	}

	public R casePostOpExpression(TRPostOpExpression node, S arg) {
		return caseExpression(node, arg);
	}

	public R caseStatement(TRStatement node, S arg) {
		return caseExpression(node, arg);
	}

	public R caseAssignmentStatement(TRAssignmentStatement node, S arg) {
		return caseStatement(node, arg);
	}

	public R caseBlockStatement(TRBlockStatement node, S arg) {
		return caseStatement(node, arg);
	}

	public R caseTRStateDesignator(TRStateDesignator node, S arg) {
		return caseExpression(node, arg);
	}

	public R caseFieldDesignator(TRFieldDesignator node, S arg) {
		return caseTRStateDesignator(node, arg);
	}

	public R caseIdentifierDesignator(TRIdentifierDesignator node, S arg) {
		return caseTRStateDesignator(node, arg);
	}

    public R caseUndefinedExpression(TRUndefinedExpression node, S arg) {
        return caseExpression(node, arg);
    }
}
