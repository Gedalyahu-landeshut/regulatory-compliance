package com.genericsoftware.regplatform.core.dto.company;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for Company Contact.
 *
 * @param id the unique identifier
 * @param siteId the site ID this contact belongs to
 * @param siteName the site name (denormalized)
 * @param title the contact title
 * @param lastName the last name
 * @param firstName the first name
 * @param jobTitle the job title
 * @param phoneNumber the phone number
 * @param email the email
 * @param createdDate when the contact was created
 * @param modifiedDate when the contact was last modified
 * @param createdBy the user who created the contact
 * @param modifiedBy the user who last modified the contact
 * @since 1.0
 */
public record CompanyContactResponse(UUID id, UUID siteId, String siteName, String title, String lastName,
        String firstName, String jobTitle, String phoneNumber, String email, ZonedDateTime createdDate,
        ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
