package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCurrencyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CurrencyResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCurrencyRequest;

import java.util.List;

/**
 * Static utility mapper for Currency reference data entity.
 *
 * @since 1.0
 */
public final class CurrencyMapper {

    private CurrencyMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateCurrencyRequest to a Currency entity.
     *
     * @param request the create request
     * @return the currency entity
     */
    public static Currency toEntity(CreateCurrencyRequest request) {
        return Currency.builder().code(request.code()).name(request.name()).build();
    }

    /**
     * Applies fields from an UpdateCurrencyRequest onto an existing Currency entity.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateCurrencyRequest request, Currency entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }

    /**
     * Converts a Currency entity to a CurrencyResponse DTO.
     *
     * @param entity the currency entity
     * @return the response DTO
     */
    public static CurrencyResponse toResponse(Currency entity) {
        if (entity == null) {
            return null;
        }
        return new CurrencyResponse(entity.getCode(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Currency entities to a list of CurrencyResponse DTOs.
     *
     * @param entities the currency entities
     * @return list of response DTOs
     */
    public static List<CurrencyResponse> toResponseList(List<Currency> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(CurrencyMapper::toResponse).toList();
    }
}
