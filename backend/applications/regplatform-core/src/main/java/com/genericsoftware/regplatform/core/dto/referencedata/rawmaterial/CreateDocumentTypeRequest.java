package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a document type.
 *
 * @param name the name of the document type
 * @param code the unique code
 * @param description the description
 * @param displayOrder the display order
 * @param active whether the document type is active
 * @since 1.0
 */
public record CreateDocumentTypeRequest(
        @NotBlank(message = "{validation.document.type.name.required}") @Size(max = 100,
                message = "{validation.document.type.name.size}") String name,

        @NotBlank(message = "{validation.document.type.code.required}") @Size(max = 50,
                message = "{validation.document.type.code.size}") @Pattern(regexp = "^[A-Z0-9_]+$",
                        message = "{validation.document.type.code.pattern}") String code,

        @Size(max = 500, message = "{validation.document.type.description.size}") String description,

        @Positive(message = "{validation.document.type.display.order.positive}") Integer displayOrder,

        Boolean active) {
}
