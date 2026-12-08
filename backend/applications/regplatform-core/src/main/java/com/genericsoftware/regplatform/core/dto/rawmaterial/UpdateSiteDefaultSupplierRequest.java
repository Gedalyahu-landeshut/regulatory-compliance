package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request DTO confirming the §5.3/§8.3 SiteCode supplier-coherence suggestion.
 *
 * <p>
 * Sent by the frontend only when the user explicitly accepts the non-blocking "update the site's default supplier?"
 * suggestion shown after a batch is created or its identification updated with a supplier different from
 * {@link com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite#getSupplierCompanyId()} for that
 * (rawMaterial, site) pair. The service never applies this automatically.
 *
 * @param supplierId the supplier to set as the site's default for this raw material
 * @param batchId the batch whose identification/creation triggered the suggestion, recorded on the resulting
 * {@code SITECODE_SUPPLIER_UPDATED} audit entry
 * @since 1.0
 */
public record UpdateSiteDefaultSupplierRequest(
        @NotNull(message = "{validation.batch.supplier.id.required}") UUID supplierId,
        @NotNull(message = "{validation.batch.id.required}") UUID batchId) {
}
