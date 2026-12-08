package com.genericsoftware.regplatform.core.mapper.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CountryResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateCountryRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateCountryRequest;

import java.util.List;

/**
 * Mapper utility for converting between Country domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming Country entities to response DTOs. Used for reference data endpoints.
 *
 * @since 1.0
 */
public final class CountryMapper {

    private CountryMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a Country entity to response DTO.
     *
     * @param entity the Country entity
     * @return response DTO with complete country data
     */
    public static CountryResponse toResponse(Country entity) {
        return new CountryResponse(entity.getCode(), entity.getName(), entity.getRegion(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Country entities to response DTOs.
     *
     * @param entities the Country entities
     * @return list of response DTOs
     */
    public static List<CountryResponse> toResponseList(List<Country> entities) {
        return entities.stream().map(CountryMapper::toResponse).toList();
    }

    /**
     * Converts a CreateCountryRequest to Country entity.
     *
     * @param request the creation request
     * @return Country entity (without audit fields, set by JPA)
     */
    public static Country toEntity(CreateCountryRequest request) {
        return Country.builder().code(request.code()).name(request.name()).region(request.region()).build();
    }

    /**
     * Updates an existing Country entity from UpdateCountryRequest.
     *
     * <p>
     * Only updates fields present in the Optional request fields. Code cannot be updated as it is the primary key.
     *
     * @param entity the existing Country entity
     * @param request the update request with optional fields
     * @return the updated entity (same instance)
     */
    public static Country updateEntity(Country entity, UpdateCountryRequest request) {
        request.name().ifPresent(entity::setName);
        request.region().ifPresent(entity::setRegion);
        request.active().ifPresent(entity::setActive);
        return entity;
    }
}
