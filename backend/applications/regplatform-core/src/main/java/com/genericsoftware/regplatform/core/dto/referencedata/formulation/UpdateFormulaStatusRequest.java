package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.util.Optional;

/**
 * Request DTO for partially updating a {@code formula_status} reference data row (MP-612 §4.1).
 *
 * <p>
 * {@code standard} is deliberately not exposed: a custom row can never become a standard one through this endpoint.
 * {@code locksComposition} is accepted here but the service refuses it on a {@code standard} row - §4.1 forbids
 * altering the lock behaviour of the seven seeded statuses, while a custom status remains free to redefine its own.
 *
 * <p>
 * Each field follows the codebase-wide partial-update contract: an omitted key and an explicit {@code null} are both
 * observed as {@link Optional#empty()} and leave the field unchanged. No field can be cleared through this endpoint;
 * every column behind it is {@code NOT NULL}.
 *
 * @since 1.0
 */
public record UpdateFormulaStatusRequest(Optional<String> code, Optional<String> label, Optional<String> color,
        Optional<Boolean> locksComposition, Optional<Integer> displayOrder, Optional<Boolean> active) {
}
