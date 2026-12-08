package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsSignalWordRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsSignalWordResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsSignalWordRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsSignalWordService;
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
@RequestMapping("/v1/reference-data/raw-materials/ghs-signal-words")
@RequiredArgsConstructor
@Slf4j
public class GhsSignalWordController {

    private final GhsSignalWordService service;

    @PostMapping
    public ResponseEntity<GhsSignalWordResponse> create(@Valid @RequestBody CreateGhsSignalWordRequest request) {
        log.debug("POST /v1/reference-data/raw-materials/ghs-signal-words");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GhsSignalWordResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/raw-materials/ghs-signal-words/{}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<GhsSignalWordResponse>> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/reference-data/raw-materials/ghs-signal-words?page={}&size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GhsSignalWordResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateGhsSignalWordRequest request) {
        log.debug("PUT /v1/reference-data/raw-materials/ghs-signal-words/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.debug("DELETE /v1/reference-data/raw-materials/ghs-signal-words/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
