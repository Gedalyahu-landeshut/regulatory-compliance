package com.genericsoftware.regplatform.core.mapper.referencedata.company;

import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import com.genericsoftware.regplatform.core.dto.referencedata.company.CompanyTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.company.CreateCompanyTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.company.UpdateCompanyTypeRequest;

import java.util.List;

/**
 * Static utility mapper for CompanyType entity.
 *
 * <p>
 * Converts between CompanyType entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class CompanyTypeMapper {

    private CompanyTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateCompanyTypeRequest to a CompanyType entity.
     *
     * @param request the create request
     * @return a new CompanyType entity
     */
    public static CompanyType toEntity(CreateCompanyTypeRequest request) {
        return CompanyType.builder().name(request.name()).build();
    }

    /**
     * Converts a CompanyType entity to a CompanyTypeResponse.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static CompanyTypeResponse toResponse(CompanyType entity) {
        return new CompanyTypeResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of CompanyType entities to a list of responses.
     *
     * @param entities the entities
     * @return list of response DTOs
     */
    public static List<CompanyTypeResponse> toResponseList(List<CompanyType> entities) {
        return entities.stream().map(CompanyTypeMapper::toResponse).toList();
    }

    /**
     * Updates a CompanyType entity with values from an UpdateCompanyTypeRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     */
    public static void updateEntity(UpdateCompanyTypeRequest request, CompanyType entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
