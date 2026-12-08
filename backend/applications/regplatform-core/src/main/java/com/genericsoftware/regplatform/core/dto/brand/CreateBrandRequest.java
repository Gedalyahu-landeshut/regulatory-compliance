package com.genericsoftware.regplatform.core.dto.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

/**
 * Request DTO for creating a Brand.
 *
 * <p>
 * The brand status is not user-controllable at creation time: {@code BrandService} assigns the seeded "Active" status
 * row. Status is mutated later via the dedicated archive/restore endpoints.
 *
 * @since 1.0
 */
public record CreateBrandRequest(
        @NotBlank(message = "{validation.brand.name.required}") @Size(max = 255,
                message = "{validation.brand.name.size}") String name,
        @Size(max = 100, message = "{validation.brand.code.size}") String brandCode,
        @NotNull(message = "{validation.brand.type.required}") UUID brandTypeId, Set<UUID> companyIds,
        @Size(max = 500) String addressStreet, @Size(max = 255) String addressCity,
        @Size(max = 20) String addressPostcode, @Size(max = 100) String addressCountry, String comment) {
}
