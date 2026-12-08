package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsRiskCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsRiskCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsRiskCodeRequest;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsRiskCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/v1/reference-data/raw-materials/ghs-risk-codes")
@RequiredArgsConstructor
@Slf4j
public class GhsRiskCodeController {

    private final GhsRiskCodeService service;

    @PostMapping
    public ResponseEntity<GhsRiskCodeResponse> create(@Valid @RequestBody CreateGhsRiskCodeRequest request) {
        log.debug("POST /v1/reference-data/raw-materials/ghs-risk-codes");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GhsRiskCodeResponse> findById(@PathVariable UUID id) {
        log.debug("GET /v1/reference-data/raw-materials/ghs-risk-codes/{}", id);
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<GhsRiskCodeResponse>> findAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("GET /v1/reference-data/raw-materials/ghs-risk-codes?page={}&size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GhsRiskCodeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateGhsRiskCodeRequest request) {
        log.debug("PUT /v1/reference-data/raw-materials/ghs-risk-codes/{}", id);
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.debug("DELETE /v1/reference-data/raw-materials/ghs-risk-codes/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pictogram")
    public ResponseEntity<GhsRiskCodeResponse> uploadPictogram(@PathVariable UUID id,
            @RequestParam("file") MultipartFile file) throws IOException {
        log.debug("POST /v1/reference-data/raw-materials/ghs-risk-codes/{}/pictogram", id);
        return ResponseEntity.ok(service.uploadPictogram(id, file));
    }

    @GetMapping("/{id}/pictogram")
    public ResponseEntity<Resource> downloadPictogram(@PathVariable UUID id) throws IOException {
        log.debug("GET /v1/reference-data/raw-materials/ghs-risk-codes/{}/pictogram", id);
        Resource resource = service.downloadPictogram(id);
        String mimeType = service.getPictogramMimeType(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .contentType(MediaType.parseMediaType(mimeType)).body(resource);
    }

    @DeleteMapping("/{id}/pictogram")
    public ResponseEntity<Void> deletePictogram(@PathVariable UUID id) throws IOException {
        log.debug("DELETE /v1/reference-data/raw-materials/ghs-risk-codes/{}/pictogram", id);
        service.deletePictogram(id);
        return ResponseEntity.noContent().build();
    }
}
