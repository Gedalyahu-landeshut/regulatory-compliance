package com.genericsoftware.regplatform.core.dto.project;

import java.util.UUID;

/**
 * One application/use a project targets (MP-729, Regulatory card) - an entry of the shared
 * {@code substance_application_and_use} list, linked through {@code project_application_use}.
 *
 * <p>
 * Deliberately narrower than {@code SubstanceApplicationAndUseResponse}: the project detail shows the entry, it does
 * not administer it, so no description, active flag or audit fields are carried. An entry deactivated after it was
 * linked is still returned, so a saved project keeps reading what it saved.
 *
 * @param id the application/use id, the value {@code UpdateProjectRequest#applicationUseIds} sends back
 * @param name the display name
 * @since 1.0
 */
public record ProjectApplicationUseResponse(UUID id, String name) {
}
