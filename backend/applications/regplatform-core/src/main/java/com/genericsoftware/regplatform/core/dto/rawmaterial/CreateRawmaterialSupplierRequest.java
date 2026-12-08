package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO for creating a new raw material supplier association.
 *
 * @param rawmaterialId the raw material ID (required)
 * @param supplierId the supplier ID (required)
 * @since 3.1.1
 */
public record CreateRawmaterialSupplierRequest(
        @NotNull(message = "{validation.rawmaterial.supplier.rawmaterial.id.not.null}") UUID rawmaterialId,
        @NotNull(message = "{validation.rawmaterial.supplier.supplier.id.not.null}") UUID supplierId) {
}
