package com.genericsoftware.regplatform.core.mapper.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketUpdateRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Static utility mapper for {@link RawmaterialSitePriceBracket}.
 *
 * @since 1.0
 */
public final class PriceBracketMapper {

    private PriceBracketMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a {@link BracketCreateRequest} to a new entity with the auto-derived qtyFrom.
     *
     * @param request the create request
     * @param packagingId the parent packaging identifier
     * @param qtyFrom auto-derived lower bound (pack size for first bracket; prev qtyTo for subsequent)
     * @return a new unsaved entity
     */
    public static RawmaterialSitePriceBracket toEntity(BracketCreateRequest request, UUID packagingId,
            BigDecimal qtyFrom) {
        return RawmaterialSitePriceBracket.builder().packagingId(packagingId).qtyFrom(qtyFrom).qtyTo(request.qtyTo())
                .price(request.price()).build();
    }

    /**
     * Applies fields from a {@link BracketUpdateRequest} onto an existing entity (partial update).
     *
     * <p>
     * {@code qtyFrom} is intentionally excluded — it is read-only.
     *
     * @param request the update request
     * @param entity the entity to modify in-place
     */
    public static void updateEntity(BracketUpdateRequest request, RawmaterialSitePriceBracket entity) {
        request.qtyTo().ifPresent(entity::setQtyTo);
        request.price().ifPresent(entity::setPrice);
    }

    /**
     * Converts an entity to a response DTO.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static BracketResponse toResponse(RawmaterialSitePriceBracket entity) {
        if (entity == null) {
            return null;
        }
        return new BracketResponse(entity.getId(), entity.getPackagingId(), entity.getQtyFrom(), entity.getQtyTo(),
                entity.getPrice(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of entities to a list of response DTOs.
     *
     * @param entities the entities to convert
     * @return list of response DTOs
     */
    public static List<BracketResponse> toResponseList(List<RawmaterialSitePriceBracket> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(PriceBracketMapper::toResponse).toList();
    }
}
