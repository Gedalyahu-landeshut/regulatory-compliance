package com.genericsoftware.regplatform.core.domain.referencedata.shared;

/**
 * Defines the type of result expected for an analysis parameter.
 *
 * <p>
 * Used by {@link AnalysisDefinition} to declare what kind of value a spec row should contain. The set of constants is
 * mirrored by the {@code chk_analysis_definition_result_type} CHECK constraint, so adding or removing one requires a
 * migration that updates that constraint.
 * </p>
 *
 * <p>
 * {@code PASS_FAIL} was removed in 4.3 (MP-594): existing rows were remapped to {@code TEXT_FREE} by migration V025,
 * both on {@code analysis_definition.result_type} and on the stamped {@code rawmaterial_specification_row.type}.
 * </p>
 *
 * @since 4.2
 */
public enum AnalysisResultType {

    /** Result is a numeric value (with optional min/max range). */
    NUMERIC,

    /** Result is free-form text (any string). */
    TEXT_FREE,

    /** Result must be one of the vocabulary values defined on the specification row itself. */
    TEXT_CONTROLLED
}
