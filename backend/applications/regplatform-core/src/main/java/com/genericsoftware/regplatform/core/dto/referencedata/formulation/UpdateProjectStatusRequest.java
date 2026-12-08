package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.util.Optional;

/**
 * Request DTO for updating a ProjectStatus (partial update support).
 *
 * @since 1.0
 */
public record UpdateProjectStatusRequest(Optional<String> name, Optional<String> color, Optional<Boolean> active) {
}
