package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing SPM (Synthetic Polymer Microparticles) status record.
 *
 * <p>
 * All fields are optional, allowing for partial updates. Only provided fields will be updated; omitted fields will
 * remain unchanged. The ID field can optionally be included for client convenience.
 * </p>
 *
 * @since 1.0
 */
public record UpdateSpmStatusRequest(UUID id, Optional<String> statusValue, Optional<String> statusJustification,
        Optional<String> assessmentMethod, Optional<String> results, Optional<Boolean> active) {
}
