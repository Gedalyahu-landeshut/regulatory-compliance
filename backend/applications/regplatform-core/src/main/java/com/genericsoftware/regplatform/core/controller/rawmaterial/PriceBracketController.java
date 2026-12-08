package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketUpdateRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.PriceBracketService;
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
 * REST controller for managing price brackets within a packaging.
 *
 * <p>
 * {@code qtyFrom} is never supplied by the caller — it is auto-derived by the service.
 *
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
public class PriceBracketController {

    private static final Logger logger = LoggerFactory.getLogger(PriceBracketController.class);

    private final PriceBracketService service;

    /**
     * Creates a new price bracket for the given packaging.
     *
     * @param packagingId the packaging identifier
     * @param request the create request (qtyTo + price only)
     * @return 201 Created with the new bracket and a Location header
     */
    @PostMapping("/v1/rawmaterial-sites/packagings/{packagingId}/brackets")
    public ResponseEntity<BracketResponse> create(@PathVariable UUID packagingId,
            @Valid @RequestBody BracketCreateRequest request) {
        logger.info("POST /v1/rawmaterial-sites/packagings/{}/brackets", packagingId);
        BracketResponse response = service.create(packagingId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .replacePath("/v1/rawmaterial-sites/brackets/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Partially updates a price bracket (qtyTo and/or price).
     *
     * @param bracketId the bracket identifier
     * @param request the partial update
     * @return 200 OK with the updated bracket
     */
    @PutMapping("/v1/rawmaterial-sites/brackets/{bracketId}")
    public ResponseEntity<BracketResponse> update(@PathVariable UUID bracketId,
            @Valid @RequestBody BracketUpdateRequest request) {
        logger.info("PUT /v1/rawmaterial-sites/brackets/{}", bracketId);
        return ResponseEntity.ok(service.update(bracketId, request));
    }

    /**
     * Deletes the last bracket of its packaging.
     *
     * @param bracketId the bracket identifier
     * @return 204 No Content
     */
    @DeleteMapping("/v1/rawmaterial-sites/brackets/{bracketId}")
    public ResponseEntity<Void> delete(@PathVariable UUID bracketId) {
        logger.info("DELETE /v1/rawmaterial-sites/brackets/{}", bracketId);
        service.delete(bracketId);
        return ResponseEntity.noContent().build();
    }
}
