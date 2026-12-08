package com.genericsoftware.regplatform.core.mapper.company;

import com.genericsoftware.regplatform.core.domain.company.CompanySite;
import com.genericsoftware.regplatform.core.dto.company.CompanySiteResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanySiteRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanySiteRequest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Static utility mapper for CompanySite entity.
 *
 * <p>
 * Converts between CompanySite entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class CompanySiteMapper {

    private CompanySiteMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateCompanySiteRequest to a CompanySite entity.
     *
     * @param request the create request
     * @param companyId the owning company ID (from path variable)
     * @return a new CompanySite entity
     */
    public static CompanySite toEntity(CreateCompanySiteRequest request, UUID companyId) {
        return CompanySite.builder().companyId(companyId).siteName(request.siteName())
                .countryCode(request.countryCode()).city(request.city()).address(request.address())
                .zipCode(request.zipCode()).stateRegion(request.stateRegion()).phoneNumber(request.phoneNumber())
                .email(request.email()).chinaManufacturer(request.chinaManufacturer()).build();
    }

    /**
     * Converts a CompanySite entity to a CompanySiteResponse.
     *
     * @param entity the entity
     * @param countryName the country name (denormalized from country table, may be null)
     * @return the response DTO
     */
    public static CompanySiteResponse toResponse(CompanySite entity, String countryName) {
        return new CompanySiteResponse(entity.getId(), entity.getCompanyId(), entity.getSiteName(),
                entity.getCountryCode(), countryName, entity.getCity(), entity.getAddress(), entity.getZipCode(),
                entity.getStateRegion(), entity.getPhoneNumber(), entity.getEmail(), entity.getChinaManufacturer(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of CompanySite entities to a list of responses with batch country name resolution.
     *
     * @param entities the entities
     * @param countryNames map of country code to country name
     * @return list of response DTOs
     */
    public static List<CompanySiteResponse> toResponseList(List<CompanySite> entities,
            Map<String, String> countryNames) {
        return entities.stream().map(entity -> toResponse(entity, countryNames.get(entity.getCountryCode()))).toList();
    }

    /**
     * Updates a CompanySite entity with values from an UpdateCompanySiteRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateCompanySiteRequest request, CompanySite entity) {
        request.siteName().ifPresent(entity::setSiteName);
        request.countryCode().ifPresent(entity::setCountryCode);
        request.city().ifPresent(entity::setCity);
        request.address().ifPresent(entity::setAddress);
        request.zipCode().ifPresent(entity::setZipCode);
        request.stateRegion().ifPresent(entity::setStateRegion);
        request.phoneNumber().ifPresent(entity::setPhoneNumber);
        request.email().ifPresent(entity::setEmail);
        request.chinaManufacturer().ifPresent(entity::setChinaManufacturer);
    }
}
