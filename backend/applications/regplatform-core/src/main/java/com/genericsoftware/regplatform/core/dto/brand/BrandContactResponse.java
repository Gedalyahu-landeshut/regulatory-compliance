package com.genericsoftware.regplatform.core.dto.brand;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for BrandContact.
 *
 * @since 1.0
 */
public record BrandContactResponse(UUID id, UUID brandId, String firstName, String lastName, String role, String email,
        String phone, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
