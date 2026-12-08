package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateSiteDefaultSupplierRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller confirming the §5.3/§8.3 SiteCode supplier-coherence suggestion (MP-604).
 *
 * <p>
 * Called only when the user explicitly accepts the non-blocking "update the site's default supplier?" suggestion shown
 * after creating or editing a batch's identification. Matches the frontend mock's TODO path exactly: {@code PATCH
 * /v1/raw-materials/{rawMaterialId}/site-codes/{siteId}}.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/site-codes")
@RequiredArgsConstructor
public class RawmaterialSiteCodeController {

    private final RawmaterialBatchService service;

    /**
     * Updates the site's default supplier for this raw material and records it on the triggering batch's audit trail.
     *
     * @param rawMaterialId the raw material ID
     * @param siteId the site ID
     * @param request the confirmation request
     * @return 204 No Content
     */
    @PatchMapping("/{siteId}")
    public ResponseEntity<Void> update(@PathVariable UUID rawMaterialId, @PathVariable UUID siteId,
            @Valid @RequestBody UpdateSiteDefaultSupplierRequest request) {
        service.updateSiteDefaultSupplier(rawMaterialId, siteId, request);
        return ResponseEntity.noContent().build();
    }
}
