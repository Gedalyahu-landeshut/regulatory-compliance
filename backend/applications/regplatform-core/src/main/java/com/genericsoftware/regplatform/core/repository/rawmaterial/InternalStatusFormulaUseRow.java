package com.genericsoftware.regplatform.core.repository.rawmaterial;

/**
 * Flat projection of a raw material's internal status as the formula-line eligibility check needs it (MP-706): the flag
 * that decides, and the code that names the status in the refusal message.
 *
 * @param internalStatusCode the internal status code, shown to the user when the material is refused
 * @param usableInFormula whether a raw material with this status may be used in a formula composition
 * @since 1.0
 */
public record InternalStatusFormulaUseRow(String internalStatusCode, Boolean usableInFormula) {
}
