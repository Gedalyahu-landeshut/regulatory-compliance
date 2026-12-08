package com.genericsoftware.regplatform.core.mapper.brand;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.domain.brand.BrandContact;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.dto.brand.BrandResponse;
import com.genericsoftware.regplatform.core.dto.brand.BrandSummaryResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandRequest;
import com.genericsoftware.regplatform.core.mapper.referencedata.brand.BrandStatusMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.brand.BrandTypeMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Static utility mapper for Brand entity.
 *
 * @since 1.0
 */
public final class BrandMapper {

    private BrandMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Converts a CreateBrandRequest to a Brand entity.
     *
     * @param request the create request
     * @param brandType the resolved brand type
     * @param brandStatus the resolved default status (typically "Active")
     * @param companies the resolved linked companies (possibly empty)
     * @return a new Brand entity
     */
    public static Brand toEntity(CreateBrandRequest request, BrandType brandType, BrandStatus brandStatus,
            Set<Company> companies) {
        return Brand.builder().name(request.name()).brandCode(request.brandCode()).brandType(brandType)
                .brandStatus(brandStatus).addressStreet(request.addressStreet()).addressCity(request.addressCity())
                .addressPostcode(request.addressPostcode()).addressCountry(request.addressCountry())
                .comment(request.comment()).companies(companies).build();
    }

    /**
     * Applies the fields from an update request to an existing Brand.
     *
     * @param request the update request
     * @param entity the entity to mutate
     * @param resolvedType the resolved brand type, or null if brandTypeId not present
     * @param resolvedCompanies the resolved linked companies, or null if companyIds not present
     */
    public static void updateEntity(UpdateBrandRequest request, Brand entity, BrandType resolvedType,
            Set<Company> resolvedCompanies) {
        request.name().ifPresent(entity::setName);
        request.brandCode().ifPresent(entity::setBrandCode);
        if (resolvedType != null) {
            entity.setBrandType(resolvedType);
        }
        if (resolvedCompanies != null) {
            entity.setCompanies(resolvedCompanies);
        }
        request.addressStreet().ifPresent(entity::setAddressStreet);
        request.addressCity().ifPresent(entity::setAddressCity);
        request.addressPostcode().ifPresent(entity::setAddressPostcode);
        request.addressCountry().ifPresent(entity::setAddressCountry);
        request.comment().ifPresent(entity::setComment);
    }

    public static BrandResponse toResponse(Brand entity, List<BrandContact> contacts) {
        List<BrandResponse.BrandCompanyRef> companyRefs = entity.getCompanies().stream()
                .map(c -> new BrandResponse.BrandCompanyRef(c.getId(), c.getName()))
                .sorted(Comparator.comparing(BrandResponse.BrandCompanyRef::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
        List<com.genericsoftware.regplatform.core.dto.brand.BrandContactResponse> contactResponses =
                contacts == null ? List.of() : contacts.stream().map(BrandContactMapper::toResponse).toList();
        return new BrandResponse(entity.getId(), entity.getName(), entity.getBrandCode(),
                BrandTypeMapper.toResponse(entity.getBrandType()),
                BrandStatusMapper.toResponse(entity.getBrandStatus()), entity.getAddressStreet(),
                entity.getAddressCity(), entity.getAddressPostcode(), entity.getAddressCountry(), entity.getComment(),
                buildLogoUrl(entity), companyRefs, contactResponses, entity.getCreatedDate(), entity.getModifiedDate(),
                entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static BrandSummaryResponse toSummaryResponse(Brand entity) {
        return new BrandSummaryResponse(entity.getId(), entity.getName(), entity.getBrandCode(),
                BrandTypeMapper.toResponse(entity.getBrandType()),
                BrandStatusMapper.toResponse(entity.getBrandStatus()), buildLogoUrl(entity), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    private static String buildLogoUrl(Brand entity) {
        return entity.getLogoDocumentId() == null ? null : "/v1/brands/" + entity.getId() + "/logo";
    }
}
