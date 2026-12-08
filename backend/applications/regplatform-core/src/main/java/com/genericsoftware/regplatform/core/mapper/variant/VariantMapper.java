package com.genericsoftware.regplatform.core.mapper.variant;

import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.variant.LatestFormulaResponse;
import com.genericsoftware.regplatform.core.dto.variant.VariantResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * Static utility mapper for Variant entity.
 *
 * <p>
 * The formula-derived values ({@code totalFormulas}, {@code latestFormula} and the latest formula's estimated cost per
 * kg) are <em>passed in</em> rather than looked up here: this mapper holds no repository, and a lookup per mapped
 * entity would be the N+1 the batch computation in {@code VariantService} exists to avoid.
 *
 * @since 1.0
 */
public final class VariantMapper {

    private VariantMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a Variant entity to a VariantResponse with no formulas.
     *
     * <p>
     * Use this only where the Variant provably has none - a freshly created one. Every other call site must use
     * {@link #toResponse(Variant, int, LatestFormulaResponse, BigDecimal, String)} with values the caller computed,
     * because serving a defaulted {@code 0} for a Variant that has formulas flips the detail card to its empty state
     * and unblocks the delete guard until the next reload.
     *
     * @param entity the entity
     * @return the response DTO, with {@code totalFormulas} 0 and {@code latestFormula} and the cost {@code null}
     */
    public static VariantResponse toResponse(Variant entity) {
        return toResponse(entity, 0, null, null, null);
    }

    /**
     * Converts a Variant entity to a VariantResponse carrying the caller's read-time formula computation.
     *
     * @param entity the entity
     * @param totalFormulas the Variant's exact formula count
     * @param latestFormula the Variant's latest formula, or {@code null} when it has none
     * @param estCostPerKg the latest formula's estimated cost per kg, or {@code null} when it cannot be estimated
     * @param estCostCurrencyCode the currency of {@code estCostPerKg}, {@code null} together with it
     * @return the response DTO
     */
    public static VariantResponse toResponse(Variant entity, int totalFormulas, LatestFormulaResponse latestFormula,
            BigDecimal estCostPerKg, String estCostCurrencyCode) {
        return new VariantResponse(entity.getId(), entity.getProject().getId(), entity.getName(), entity.getCode(),
                entity.getShade(), entity.getDescription(), entity.getTexture(), entity.getFragrance(),
                entity.getColor(), totalFormulas, latestFormula, estCostPerKg, estCostCurrencyCode,
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Variant entities to a list of VariantResponse DTOs, each with no formulas.
     *
     * @param entities the entities
     * @return the response DTOs
     */
    public static List<VariantResponse> toResponseList(List<Variant> entities) {
        return entities.stream().map(VariantMapper::toResponse).toList();
    }
}
