package com.genericsoftware.regplatform.core.controller.warning;

import com.genericsoftware.regplatform.core.dto.warning.WarningResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateWarningRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateWarningRequest;
import com.genericsoftware.regplatform.core.service.warning.RawMaterialWarningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing raw material warnings.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/warnings")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialWarningController {

    private final RawMaterialWarningService service;

    @PostMapping
    public ResponseEntity<WarningResponse> addWarning(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateWarningRequest request) {
        log.debug("POST /v1/raw-materials/{}/warnings", rawMaterialId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addWarning(rawMaterialId, request));
    }

    @GetMapping("/{warningId}")
    public ResponseEntity<WarningResponse> findById(@PathVariable UUID warningId) {
        log.debug("GET /v1/raw-materials/{}/warnings/{}", "rawMaterialId", warningId);
        return ResponseEntity.ok(service.findById(warningId));
    }

    @GetMapping
    public ResponseEntity<Page<WarningResponse>> findByRawMaterial(@PathVariable UUID rawMaterialId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/raw-materials/{}/warnings?page={}&size={}", rawMaterialId, page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findByRawMaterial(rawMaterialId, pageable));
    }

    @PutMapping("/{warningId}")
    public ResponseEntity<WarningResponse> update(@PathVariable UUID warningId,
            @Valid @RequestBody UpdateWarningRequest request) {
        log.debug("PUT /v1/raw-materials/{}/warnings/{}", "rawMaterialId", warningId);
        return ResponseEntity.ok(service.update(warningId, request));
    }

    @DeleteMapping("/{warningId}")
    public ResponseEntity<Void> removeWarning(@PathVariable UUID warningId) {
        log.debug("DELETE /v1/raw-materials/{}/warnings/{}", "rawMaterialId", warningId);
        service.removeWarning(warningId);
        return ResponseEntity.noContent().build();
    }
}
