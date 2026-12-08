package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialGhsLabelingRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialGhsLabelingResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialGhsLabelingRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialGhsLabelingService;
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
@RequestMapping("/v1/raw-materials/{rawMaterialId}/ghs-labeling")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialGhsLabelingController {

    private final RawMaterialGhsLabelingService service;

    @PostMapping
    public ResponseEntity<RawMaterialGhsLabelingResponse> create(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody CreateRawMaterialGhsLabelingRequest request) {
        log.debug("POST /v1/raw-materials/{}/ghs-labeling", rawMaterialId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(rawMaterialId, request));
    }

    @GetMapping
    public ResponseEntity<RawMaterialGhsLabelingResponse> findByRawMaterialId(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/ghs-labeling", rawMaterialId);
        return ResponseEntity.ok(service.findByRawMaterialId(rawMaterialId));
    }

    @PutMapping
    public ResponseEntity<RawMaterialGhsLabelingResponse> update(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody UpdateRawMaterialGhsLabelingRequest request) {
        log.debug("PUT /v1/raw-materials/{}/ghs-labeling", rawMaterialId);
        return ResponseEntity.ok(service.update(rawMaterialId, request));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable UUID rawMaterialId) {
        log.debug("DELETE /v1/raw-materials/{}/ghs-labeling", rawMaterialId);
        service.delete(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
