package com.genericsoftware.regplatform.core.dto.brand;

import jakarta.validation.constraints.Email;

import java.util.Optional;

/**
 * Request DTO for updating a BrandContact (partial update support).
 *
 * @since 1.0
 */
public record UpdateBrandContactRequest(Optional<String> firstName, Optional<String> lastName, Optional<String> role,
        @Email(message = "{validation.brand.contact.email.invalid}") Optional<String> email, Optional<String> phone) {
}
