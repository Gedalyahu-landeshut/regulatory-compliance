package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating a raw material supplier association (partial update support).
 *
 * @param supplierId the supplier ID (optional)
 * @since 3.1.1
 */
public record UpdateRawmaterialSupplierRequest(Optional<UUID> supplierId) {
}
