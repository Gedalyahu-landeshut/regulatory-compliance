package com.genericsoftware.regplatform.core.dto.formula;

/**
 * Response DTO for a suggested (not yet reserved) Formula Code.
 *
 * <p>
 * Mirrors {@code ProjectCodeSuggestionResponse}: the suggestion is a pure read that reserves nothing. The user may edit
 * it freely before saving, and {@code FormulaService#create} re-validates uniqueness at creation time regardless, so a
 * concurrent create between the suggestion and the save is rejected there rather than silently accepted.
 *
 * @param code the suggested code, e.g. {@code "PRJ5234MA-1.04"}
 * @since 1.0
 */
public record FormulaCodeSuggestionResponse(String code) {
}
