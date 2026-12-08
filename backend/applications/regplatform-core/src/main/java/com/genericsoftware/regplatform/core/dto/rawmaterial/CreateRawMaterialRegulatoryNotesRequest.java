package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for creating raw material regulatory notes.
 *
 * @param rawmaterialId the raw material ID
 * @param notes the regulatory notes content
 * @since 5.1
 */
public record CreateRawMaterialRegulatoryNotesRequest(
        @NotNull(message = "Raw material ID is required") UUID rawmaterialId,
        @NotBlank(message = "Notes are required") String notes) {
}
