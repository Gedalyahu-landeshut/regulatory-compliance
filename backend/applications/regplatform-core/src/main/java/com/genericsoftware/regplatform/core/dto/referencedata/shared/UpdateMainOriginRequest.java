package com.genericsoftware.regplatform.core.dto.referencedata.shared;

import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for updating a MainOrigin (partial update support).
 *
 * @param name the origin name (optional, max 255 characters)
 * @param active whether this main origin record is active and available for selection
 * @since 4.1.1
 */
public record UpdateMainOriginRequest(
        @Size(max = 255, message = "{validation.main.origin.name.size}") Optional<String> name,
        Optional<Boolean> active) {
}
