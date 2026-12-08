package com.genericsoftware.regplatform.core.dto.formula;

/**
 * Response DTO reporting whether a Formula Code is currently free.
 *
 * <p>
 * The answer is case-INSENSITIVE, matching {@code FormulaService#create}'s {@code existsByCodeIgnoreCase} pre-check: a
 * code differing from an existing one only by case is reported as unavailable, because creating it would be refused.
 *
 * <p>
 * This is a pure read and reserves nothing. It answers "is this code free RIGHT NOW", not "will this code still be free
 * when you save" - nothing serialises the two, so {@code create} remains the authority and may still return 409.
 *
 * @param code the code that was checked, echoed back exactly as submitted so a caller handling several checks can match
 * the answer to its question
 * @param available true when no formula currently uses that code, case-insensitively
 * @since 1.0
 */
public record FormulaCodeAvailabilityResponse(String code, boolean available) {
}
