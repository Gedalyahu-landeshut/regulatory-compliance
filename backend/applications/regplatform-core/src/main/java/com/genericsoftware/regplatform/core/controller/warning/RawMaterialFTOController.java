package com.genericsoftware.regplatform.core.controller.warning;

import com.genericsoftware.regplatform.core.dto.warning.FTOResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateFTORequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateFTORequest;
import com.genericsoftware.regplatform.core.service.warning.RawMaterialFTOService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing raw material Freedom to Operate (FTO) information.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/fto")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialFTOController {

    private final RawMaterialFTOService service;

    @PostMapping
    public ResponseEntity<FTOResponse> createOrUpdate(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateFTORequest request) {
        log.debug("POST /v1/raw-materials/{}/fto", rawMaterialId);
        FTOResponse response = service.createOrUpdate(rawMaterialId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<FTOResponse> get(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/fto", rawMaterialId);
        return ResponseEntity.ok(service.getByRawMaterial(rawMaterialId));
    }

    @PutMapping
    public ResponseEntity<FTOResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateFTORequest request) {
        log.debug("PUT /v1/raw-materials/{}/fto", rawMaterialId);
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        log.debug("DELETE /v1/raw-materials/{}/fto", rawMaterialId);
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
