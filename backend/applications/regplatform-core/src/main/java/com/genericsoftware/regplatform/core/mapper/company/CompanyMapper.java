package com.genericsoftware.regplatform.core.mapper.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import com.genericsoftware.regplatform.core.dto.company.CompanyResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.company.CompanyTypeResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.company.CompanyTypeMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Static utility mapper for Company entity.
 *
 * <p>
 * Converts between Company entities and DTOs using static methods.
 *
 * @since 1.0
 */
public final class CompanyMapper {

    private CompanyMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateCompanyRequest to a Company entity.
     *
     * @param request the create request
     * @param resolvedTypes the resolved CompanyType entities (fetched and validated by service)
     * @return a new Company entity
     */
    public static Company toEntity(CreateCompanyRequest request, Set<CompanyType> resolvedTypes) {
        return Company.builder().name(request.name()).web(request.web()).totalRevenue(request.totalRevenue())
                .worldwideWorkforce(request.worldwideWorkforce()).companyCode(request.companyCode())
                .isSubsidiary(request.isSubsidiary()).subsidiaryOfId(request.subsidiaryOfId())
                .comment(request.comment()).companyTypes(resolvedTypes).build();
    }

    /**
     * Converts a Company entity to a CompanyResponse.
     *
     * @param entity the entity
     * @param subsidiaryOfName the parent company name (may be null)
     * @return the response DTO
     */
    public static CompanyResponse toResponse(Company entity, String subsidiaryOfName) {
        List<CompanyTypeResponse> companyTypes = entity.getCompanyTypes().stream().map(CompanyTypeMapper::toResponse)
                .sorted(Comparator.comparing(CompanyTypeResponse::name)).toList();
        return new CompanyResponse(entity.getId(), entity.getName(), entity.getWeb(), entity.getTotalRevenue(),
                entity.getWorldwideWorkforce(), entity.getCompanyCode(), entity.isSubsidiary(),
                entity.getSubsidiaryOfId(), subsidiaryOfName, companyTypes, entity.getComment(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Company entities to a list of responses with batch parent name resolution.
     *
     * @param entities the entities
     * @param parentNames map of parent company ID to parent company name
     * @return list of response DTOs
     */
    public static List<CompanyResponse> toResponseList(List<Company> entities, Map<UUID, String> parentNames) {
        return entities.stream()
                .map(entity -> toResponse(entity,
                        entity.getSubsidiaryOfId() != null ? parentNames.get(entity.getSubsidiaryOfId()) : null))
                .toList();
    }

    /**
     * Updates a Company entity with values from an UpdateCompanyRequest.
     *
     * @param request the update request
     * @param entity the entity to update
     * @param resolvedTypes the resolved CompanyType entities (null if companyTypeIds not present in request)
     */
    public static void updateEntity(UpdateCompanyRequest request, Company entity, Set<CompanyType> resolvedTypes) {
        request.name().ifPresent(entity::setName);
        request.web().ifPresent(entity::setWeb);
        request.totalRevenue().ifPresent(entity::setTotalRevenue);
        request.worldwideWorkforce().ifPresent(entity::setWorldwideWorkforce);
        request.companyCode().ifPresent(entity::setCompanyCode);
        request.isSubsidiary().ifPresent(entity::setSubsidiary);
        request.subsidiaryOfId().ifPresent(entity::setSubsidiaryOfId);
        if (resolvedTypes != null) {
            entity.setCompanyTypes(resolvedTypes);
        }
        request.comment().ifPresent(entity::setComment);
        request.active().ifPresent(entity::setActive);
    }
}
