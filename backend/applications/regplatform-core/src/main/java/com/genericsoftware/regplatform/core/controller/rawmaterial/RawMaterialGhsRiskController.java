package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialGhsRiskRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialGhsRiskResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialGhsRiskRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialGhsRiskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/ghs-risk")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialGhsRiskController {

    private final RawMaterialGhsRiskService service;

    @PostMapping
    public ResponseEntity<RawMaterialGhsRiskResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialGhsRiskRequest request) {
        log.debug("POST /v1/raw-materials/{}/ghs-risk", rawMaterialId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(rawMaterialId, request));
    }

    @GetMapping
    public ResponseEntity<RawMaterialGhsRiskResponse> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/ghs-risk", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    @PutMapping
    public ResponseEntity<RawMaterialGhsRiskResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateRawMaterialGhsRiskRequest request) {
        log.debug("PUT /v1/raw-materials/{}/ghs-risk", rawMaterialId);
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        log.debug("DELETE /v1/raw-materials/{}/ghs-risk", rawMaterialId);
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
