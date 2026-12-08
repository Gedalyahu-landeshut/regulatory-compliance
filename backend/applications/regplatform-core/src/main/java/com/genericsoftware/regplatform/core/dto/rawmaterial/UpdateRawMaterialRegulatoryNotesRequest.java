package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for updating raw material regulatory notes.
 *
 * @param notes the regulatory notes content (required, cannot be blank)
 * @since 5.1
 */
public record UpdateRawMaterialRegulatoryNotesRequest(@NotBlank(message = "Notes are required") String notes) {
}
