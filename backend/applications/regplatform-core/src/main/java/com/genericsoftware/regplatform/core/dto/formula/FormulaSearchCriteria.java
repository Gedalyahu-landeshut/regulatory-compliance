package com.genericsoftware.regplatform.core.dto.formula;

import java.util.Optional;
import java.util.UUID;

/**
 * Search criteria for filtering formulas (MP-612 §3.1).
 *
 * <p>
 * All fields are wrapped in {@code Optional} so an omitted filter contributes no predicate at all, rather than silently
 * becoming a comparison against {@code null}.
 *
 * @param search free-text search matched against the formula code, external code, name, the PARENT VARIANT's code, and
 * the GRANDPARENT PROJECT's code and name
 * @param variantId restrict to formulas of a single Variant
 * @param projectId restrict to formulas whose parent Variant belongs to a single Project; a Formula carries no direct
 * project column, so this filter walks {@code formula -> variant -> project}
 * @param brandId restrict to formulas whose Project carries a single Brand; the chain is
 * {@code formula -> variant -> project -> brand}, and because a Project's brand is nullable a formula on a brand-less
 * project matches no {@code brandId}
 * @param status restrict to a single status, named by its stable code (e.g. {@code VALIDATED_ACTIVE})
 * @param industrialSiteId restrict to a single manufacturing site
 * @param formulatorId restrict to a single formulator
 * @param premixOnly when present and {@code true}, restrict to formulas usable as a pre-mix; a {@code false} value
 * imposes no restriction, matching the frontend's "Pre-mix only" toggle rather than inverting it
 * @since 1.0
 */
public record FormulaSearchCriteria(Optional<String> search, Optional<UUID> variantId, Optional<UUID> projectId,
        Optional<UUID> brandId, Optional<String> status, Optional<UUID> industrialSiteId, Optional<UUID> formulatorId,
        Optional<Boolean> premixOnly) {
}
