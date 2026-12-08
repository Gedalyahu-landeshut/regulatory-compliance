package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new OriginType.
 *
 * @param name the unique name of the origin type (e.g., Végétal, Animal, Minéral, Synthétique)
 * @since 4.2.0
 */
public record CreateOriginTypeRequest(@NotBlank(message = "{validation.origin.type.name.required}") @Size(min = 1,
        max = 200, message = "{validation.origin.type.name.size}") String name) {
}
