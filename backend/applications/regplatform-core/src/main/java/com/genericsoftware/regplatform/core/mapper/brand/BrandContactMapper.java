package com.genericsoftware.regplatform.core.mapper.brand;

import com.genericsoftware.regplatform.core.domain.brand.BrandContact;
import com.genericsoftware.regplatform.core.dto.brand.BrandContactResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandContactRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandContactRequest;

import java.util.UUID;

/**
 * Static utility mapper for BrandContact entity.
 *
 * @since 1.0
 */
public final class BrandContactMapper {

    private BrandContactMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static BrandContact toEntity(UUID brandId, CreateBrandContactRequest request) {
        return BrandContact.builder().brandId(brandId).firstName(request.firstName()).lastName(request.lastName())
                .role(request.role()).email(request.email()).phone(request.phone()).build();
    }

    public static BrandContactResponse toResponse(BrandContact entity) {
        return new BrandContactResponse(entity.getId(), entity.getBrandId(), entity.getFirstName(),
                entity.getLastName(), entity.getRole(), entity.getEmail(), entity.getPhone(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static void updateEntity(UpdateBrandContactRequest request, BrandContact entity) {
        request.firstName().ifPresent(entity::setFirstName);
        request.lastName().ifPresent(entity::setLastName);
        request.role().ifPresent(entity::setRole);
        request.email().ifPresent(entity::setEmail);
        request.phone().ifPresent(entity::setPhone);
    }
}
