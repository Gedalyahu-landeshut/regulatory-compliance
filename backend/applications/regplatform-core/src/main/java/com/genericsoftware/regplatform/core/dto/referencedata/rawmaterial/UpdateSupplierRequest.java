package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating a supplier (partial update support).
 *
 * @param code the supplier code (optional)
 * @param name the supplier name (optional)
 * @since 3.1.1
 */
public record UpdateSupplierRequest(Optional<String> code, Optional<String> name) {
}
