package com.genericsoftware.regplatform.core.mapper.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;

import java.util.List;

/**
 * Static utility mapper for the Formula entity (MP-612).
 *
 * <p>
 * There is deliberately no {@code toEntity} / {@code updateEntity} pair here. Creating a formula requires resolving
 * four reference rows (Variant, Site, TeamMember, FormulaStatus) and initialising the status from the specification
 * rather than from the request, and updating one requires writing an audit entry per changed attribute - neither is
 * expressible as a field copy, so both live in {@code FormulaService} where the reference lookups and the audit trail
 * are.
 *
 * @since 1.0
 */
public final class FormulaMapper {

    /**
     * The text served where a formula has no name - and, on a composition line that references no pre-mix, no code
     * either.
     *
     * <p>
     * {@code formula.name} is nullable while every client type that carries it is not, so the empty string is the one
     * answer the whole feature gives: the composition line's pre-mix trio
     * ({@link FormulaCompositionMapper#toLineResponse(com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine)}),
     * the ingredient search's candidates and the pre-mix tree's own name. It is declared ONCE here, beside the
     * Formula-to-DTO mapping it belongs to, rather than per caller - three copies disagreed about nothing but were
     * three things to keep in step.
     *
     * <p>
     * A nested pre-mix NODE is the deliberate exception: it falls back to the pre-mix's CODE, because that shape
     * renders no code beside the name and a nameless level would otherwise be unidentifiable (AC-E1). See
     * {@link PremixTreeMapper}.
     *
     * @since 1.0
     */
    public static final String NO_FORMULA_NAME = "";

    private FormulaMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps a formula to its response representation, flattening the display name of each related row so the client
     * renders names rather than identifiers.
     *
     * <p>
     * {@code locksComposition} is copied from the status reference row (§4.4) so the client never infers the lock from
     * a hardcoded list of status codes.
     *
     * @param entity the formula
     * @return the response DTO
     */
    public static FormulaResponse toResponse(Formula entity) {
        FormulaStatus status = entity.getStatus();
        return new FormulaResponse(entity.getId(), entity.getVariant().getId(), entity.getVariant().getCode(),
                entity.getCode(), entity.getExternalCode(), entity.getName(), entity.getSite().getId(),
                entity.getSite().getName(), entity.getFormulator().getId(), entity.getFormulator().getDisplayName(),
                status.getId(), status.getCode(), status.getLabel(), status.getLocksComposition(),
                entity.getReferenceWeightG(), entity.getVersionReason(), entity.getNotes(), entity.getIsPremix(),
                entity.getDuplicatedFromCode(), entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Maps a list of formulas to their response representations.
     *
     * @param entities the formulas
     * @return the response DTOs
     */
    public static List<FormulaResponse> toResponseList(List<Formula> entities) {
        return entities.stream().map(FormulaMapper::toResponse).toList();
    }
}
