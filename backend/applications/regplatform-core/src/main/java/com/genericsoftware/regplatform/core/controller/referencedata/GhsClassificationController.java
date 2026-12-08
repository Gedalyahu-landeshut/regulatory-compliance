package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsClassificationRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsClassificationResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsClassificationRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsClassificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/reference-data/raw-materials/ghs-classifications")
@RequiredArgsConstructor
@Slf4j
public class GhsClassificationController {

    private final GhsClassificationService service;

    @PostMapping
    public ResponseEntity<GhsClassificationResponse> create(
            @Valid @RequestBody CreateGhsClassificationRequest request) {
        log.debug("POST /v1/reference-data/raw-materials/ghs-classifications");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GhsClassificationResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/raw-materials/ghs-classifications/{}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<GhsClassificationResponse>> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/reference-data/raw-materials/ghs-classifications?page={}&size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GhsClassificationResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateGhsClassificationRequest request) {
        log.debug("PUT /v1/reference-data/raw-materials/ghs-classifications/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.debug("DELETE /v1/reference-data/raw-materials/ghs-classifications/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
