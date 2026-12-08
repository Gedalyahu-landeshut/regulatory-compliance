package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.UUID;

/**
 * Response DTO for document type.
 *
 * @param id the unique identifier
 * @param name the name of the document type
 * @param code the unique code
 * @param description the description
 * @param displayOrder the display order
 * @param active whether the document type is active
 * @since 1.0
 */
public record DocumentTypeResponse(UUID id, String name, String code, String description, Integer displayOrder,
        Boolean active) {
}
