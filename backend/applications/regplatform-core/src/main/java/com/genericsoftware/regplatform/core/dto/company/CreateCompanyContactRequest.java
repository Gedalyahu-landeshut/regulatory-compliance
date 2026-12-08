package com.genericsoftware.regplatform.core.dto.company;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for creating a Company Contact.
 *
 * @param siteId the site ID this contact belongs to (required)
 * @param title the contact title (optional, e.g. Mr., Mrs.)
 * @param lastName the last name (required)
 * @param firstName the first name (optional)
 * @param jobTitle the job title (optional)
 * @param phoneNumber the phone number (optional)
 * @param email the email (optional)
 * @since 1.0
 */
public record CreateCompanyContactRequest(
        @NotNull(message = "{validation.company.contact.site.id.required}") UUID siteId, String title,
        @NotBlank(message = "{validation.company.contact.last.name.required}") String lastName, String firstName,
        String jobTitle, String phoneNumber, String email) {
}
