package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingUpdateRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.PackagingService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller for managing packagings within a site's price offer.
 *
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
public class PackagingController {

    private static final Logger logger = LoggerFactory.getLogger(PackagingController.class);

    private final PackagingService service;

    /**
     * Creates a new packaging under the active offer for the given site.
     *
     * @param siteId the rawmaterial site association identifier
     * @param request the packaging data
     * @return 201 Created with the new packaging and a Location header
     */
    @PostMapping("/v1/rawmaterial-sites/{siteId}/offer/packagings")
    public ResponseEntity<PackagingResponse> create(@PathVariable UUID siteId,
            @Valid @RequestBody PackagingCreateRequest request) {
        logger.info("POST /v1/rawmaterial-sites/{}/offer/packagings", siteId);
        PackagingResponse response = service.create(siteId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .replacePath("/v1/rawmaterial-sites/packagings/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Partially updates a packaging.
     *
     * @param packagingId the packaging identifier
     * @param request the partial update
     * @return 200 OK with the updated packaging
     */
    @PutMapping("/v1/rawmaterial-sites/packagings/{packagingId}")
    public ResponseEntity<PackagingResponse> update(@PathVariable UUID packagingId,
            @Valid @RequestBody PackagingUpdateRequest request) {
        logger.info("PUT /v1/rawmaterial-sites/packagings/{}", packagingId);
        return ResponseEntity.ok(service.update(packagingId, request));
    }

    /**
     * Deletes a packaging and all its brackets.
     *
     * @param packagingId the packaging identifier
     * @return 204 No Content
     */
    @DeleteMapping("/v1/rawmaterial-sites/packagings/{packagingId}")
    public ResponseEntity<Void> delete(@PathVariable UUID packagingId) {
        logger.info("DELETE /v1/rawmaterial-sites/packagings/{}", packagingId);
        service.delete(packagingId);
        return ResponseEntity.noContent().build();
    }
}
