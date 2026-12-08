package com.genericsoftware.regplatform.core.mapper.company;

import com.genericsoftware.regplatform.core.domain.company.CompanyContact;
import com.genericsoftware.regplatform.core.dto.company.CompanyContactResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyContactRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyContactRequest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Static utility mapper for CompanyContact entity.
 *
 * <p>
 * Converts between CompanyContact entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class CompanyContactMapper {

    private CompanyContactMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateCompanyContactRequest to a CompanyContact entity.
     *
     * @param request the create request
     * @return a new CompanyContact entity
     */
    public static CompanyContact toEntity(CreateCompanyContactRequest request) {
        return CompanyContact.builder().siteId(request.siteId()).title(request.title()).lastName(request.lastName())
                .firstName(request.firstName()).jobTitle(request.jobTitle()).phoneNumber(request.phoneNumber())
                .email(request.email()).build();
    }

    /**
     * Converts a CompanyContact entity to a CompanyContactResponse.
     *
     * @param entity the entity
     * @param siteName the site name (denormalized, may be null)
     * @return the response DTO
     */
    public static CompanyContactResponse toResponse(CompanyContact entity, String siteName) {
        return new CompanyContactResponse(entity.getId(), entity.getSiteId(), siteName, entity.getTitle(),
                entity.getLastName(), entity.getFirstName(), entity.getJobTitle(), entity.getPhoneNumber(),
                entity.getEmail(), entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(),
                entity.getModifiedBy());
    }

    /**
     * Converts a list of CompanyContact entities to a list of responses with batch site name resolution.
     *
     * @param entities the entities
     * @param siteNames map of site ID to site name
     * @return list of response DTOs
     */
    public static List<CompanyContactResponse> toResponseList(List<CompanyContact> entities,
            Map<UUID, String> siteNames) {
        return entities.stream().map(entity -> toResponse(entity, siteNames.get(entity.getSiteId()))).toList();
    }

    /**
     * Updates a CompanyContact entity with values from an UpdateCompanyContactRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateCompanyContactRequest request, CompanyContact entity) {
        request.siteId().ifPresent(entity::setSiteId);
        request.title().ifPresent(entity::setTitle);
        request.lastName().ifPresent(entity::setLastName);
        request.firstName().ifPresent(entity::setFirstName);
        request.jobTitle().ifPresent(entity::setJobTitle);
        request.phoneNumber().ifPresent(entity::setPhoneNumber);
        request.email().ifPresent(entity::setEmail);
    }
}
