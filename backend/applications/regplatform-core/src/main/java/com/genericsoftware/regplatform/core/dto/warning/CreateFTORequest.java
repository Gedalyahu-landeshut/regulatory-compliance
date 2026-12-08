package com.genericsoftware.regplatform.core.dto.warning;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating RawMaterialFTO (Freedom to Operate).
 *
 * @param ftoText the Freedom to Operate text content
 * @since 1.0
 */
public record CreateFTORequest(@NotBlank(message = "{validation.fto.text.required}") String ftoText) {
}
