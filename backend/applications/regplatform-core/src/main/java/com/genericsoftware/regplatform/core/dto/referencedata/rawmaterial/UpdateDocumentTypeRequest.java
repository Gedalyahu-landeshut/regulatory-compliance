package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating a document type.
 *
 * <p>
 * All fields are optional to support partial updates. Validation of field content (when present) is performed in the
 * service layer to avoid conflicts with Optional type constraints.
 *
 * @param name the name of the document type (optional, max 100 chars when provided)
 * @param code the unique code (optional, max 50 chars, uppercase alphanumeric+underscore when provided)
 * @param description the description (optional, max 500 chars when provided)
 * @param displayOrder the display order (optional, must be positive when provided)
 * @param active whether the document type is active (optional)
 * @since 1.0
 */
public record UpdateDocumentTypeRequest(Optional<String> name,

        Optional<String> code,

        Optional<String> description,

        Optional<Integer> displayOrder,

        Optional<Boolean> active) {
}
