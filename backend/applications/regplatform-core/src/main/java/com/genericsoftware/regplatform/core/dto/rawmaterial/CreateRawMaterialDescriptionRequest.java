package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a raw material description.
 *
 * <p>
 * The raw material ID is provided as a path variable in the request URL, not in the request body.
 *
 * @since 1.0
 */
public record CreateRawMaterialDescriptionRequest(String description,

        UUID productTypeId,

        LocalDate launchDate) {
}
