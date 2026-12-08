package com.genericsoftware.regplatform.core.dto.brand;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a BrandContact.
 *
 * @since 1.0
 */
public record CreateBrandContactRequest(
        @NotBlank(message = "{validation.brand.contact.first.name.required}") @Size(max = 255) String firstName,
        @NotBlank(message = "{validation.brand.contact.last.name.required}") @Size(max = 255) String lastName,
        @Size(max = 255) String role,
        @Email(message = "{validation.brand.contact.email.invalid}") @Size(max = 255) String email,
        @Size(max = 50) String phone) {
}
