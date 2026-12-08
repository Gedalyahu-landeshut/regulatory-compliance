package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a raw material description.
 *
 * <p>
 * All fields are optional to support partial updates.
 *
 * @since 1.0
 */
public record UpdateRawMaterialDescriptionRequest(Optional<String> description, Optional<UUID> productTypeId,
        Optional<LocalDate> launchDate) {
}
