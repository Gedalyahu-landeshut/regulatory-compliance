package com.genericsoftware.regplatform.core.dto.company;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a Company Contact (partial update support).
 *
 * @param siteId the site ID (optional)
 * @param title the contact title (optional)
 * @param lastName the last name (optional)
 * @param firstName the first name (optional)
 * @param jobTitle the job title (optional)
 * @param phoneNumber the phone number (optional)
 * @param email the email (optional)
 * @since 1.0
 */
public record UpdateCompanyContactRequest(Optional<UUID> siteId, Optional<String> title, Optional<String> lastName,
        Optional<String> firstName, Optional<String> jobTitle, Optional<String> phoneNumber, Optional<String> email) {
}
