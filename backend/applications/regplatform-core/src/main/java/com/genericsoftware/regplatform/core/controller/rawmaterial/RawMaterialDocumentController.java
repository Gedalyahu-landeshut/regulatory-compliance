package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.ExpirationSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDocumentRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialDocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

/**
 * REST controller for raw material document management.
 *
 * <p>
 * Provides advanced document management API for raw materials including expiration tracking, status management, and
 * dynamic search. All endpoints are prefixed with /v1/raw-materials/{rawMaterialId}/documents.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/documents")
@RequiredArgsConstructor
@Slf4j
public class RawMaterialDocumentController {

    private final RawMaterialDocumentService rawMaterialDocumentService;

    /**
     * Creates a new raw material document.
     *
     * @param rawMaterialId the raw material ID
     * @param documentName the document name
     * @param documentTypeId the document type ID
     * @param languageCode the language code
     * @param documentDate the document date (optional)
     * @param documentExpirationDate the document expiration date (optional)
     * @param documentRequestDate the document request date (optional)
     * @param comment optional comment
     * @param file the file to upload
     * @return 201 Created with the created document and Location header
     * @throws IOException if file processing fails
     */
    @PostMapping
    public ResponseEntity<RawMaterialDocumentResponse> createDocument(@PathVariable UUID rawMaterialId,
            @RequestParam("documentName") String documentName, @RequestParam("documentTypeId") UUID documentTypeId,
            @RequestParam("languageCode") String languageCode,
            @RequestParam(value = "documentDate",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate documentDate,
            @RequestParam(value = "documentExpirationDate",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate documentExpirationDate,
            @RequestParam(value = "documentRequestDate",
                    required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate documentRequestDate,
            @RequestParam(value = "comment", required = false) String comment, @RequestParam("file") MultipartFile file)
            throws IOException {
        log.info("POST /v1/raw-materials/{}/documents - Creating document: {}", rawMaterialId, documentName);

        RawMaterialDocumentResponse response = rawMaterialDocumentService.createDocument(rawMaterialId, documentName,
                documentTypeId, languageCode, documentDate, documentExpirationDate, documentRequestDate, comment, file);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a raw material document by ID.
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @return 200 OK with the document
     */
    @GetMapping("/{documentId}")
    public ResponseEntity<RawMaterialDocumentResponse> getDocument(@PathVariable UUID rawMaterialId,
            @PathVariable UUID documentId) {
        log.info("GET /v1/raw-materials/{}/documents/{}", rawMaterialId, documentId);

        RawMaterialDocumentResponse response = rawMaterialDocumentService.findById(rawMaterialId, documentId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all documents for a raw material with pagination.
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination parameters
     * @return 200 OK with page of documents
     */
    @GetMapping
    public ResponseEntity<Page<RawMaterialDocumentResponse>> getDocuments(@PathVariable UUID rawMaterialId,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /v1/raw-materials/{}/documents - Page: {}, Size: {}", rawMaterialId, pageable.getPageNumber(),
                pageable.getPageSize());

        Page<RawMaterialDocumentResponse> response =
                rawMaterialDocumentService.findByRawMaterialId(rawMaterialId, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Searches raw material documents with dynamic criteria.
     *
     * @param rawMaterialId the raw material ID (optional for global search)
     * @param documentTypeId filter by document type ID
     * @param languageCode filter by language code
     * @param status filter by document status
     * @param expiringBefore filter by documents expiring before this date
     * @param expiringAfter filter by documents expiring after this date
     * @param pageable pagination parameters
     * @return 200 OK with page of documents
     */
    @GetMapping("/search")
    public ResponseEntity<Page<RawMaterialDocumentResponse>> searchDocuments(
            @PathVariable(required = false) UUID rawMaterialId, @RequestParam(required = false) UUID documentTypeId,
            @RequestParam(required = false) String languageCode,
            @RequestParam(required = false) com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiringBefore,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiringAfter,
            @PageableDefault(size = 20, sort = "documentExpirationDate",
                    direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("GET /v1/raw-materials/{}/documents/search", rawMaterialId);

        RawMaterialDocumentSearchCriteria criteria = new RawMaterialDocumentSearchCriteria(rawMaterialId,
                documentTypeId, languageCode, status, expiringBefore, expiringAfter);

        Page<RawMaterialDocumentResponse> response = rawMaterialDocumentService.searchDocuments(criteria, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Updates a raw material document's metadata.
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @param request the update request
     * @return 200 OK with the updated document
     */
    @PutMapping("/{documentId}")
    public ResponseEntity<RawMaterialDocumentResponse> updateDocument(@PathVariable UUID rawMaterialId,
            @PathVariable UUID documentId, @Valid @RequestBody UpdateRawMaterialDocumentRequest request) {
        log.info("PUT /v1/raw-materials/{}/documents/{}", rawMaterialId, documentId);

        RawMaterialDocumentResponse response =
                rawMaterialDocumentService.updateDocument(rawMaterialId, documentId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a raw material document.
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @return 204 No Content
     * @throws IOException if file deletion fails
     */
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID rawMaterialId, @PathVariable UUID documentId)
            throws IOException {
        log.info("DELETE /v1/raw-materials/{}/documents/{}", rawMaterialId, documentId);

        rawMaterialDocumentService.deleteDocument(rawMaterialId, documentId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Downloads a raw material document's file content.
     *
     * <p>
     * Returns the file as a Spring Resource for memory-efficient streaming downloads.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @return 200 OK with file content (streaming)
     * @throws IOException if file cannot be loaded
     */
    @GetMapping("/{documentId}/download")
    public ResponseEntity<org.springframework.core.io.Resource> downloadDocument(@PathVariable UUID rawMaterialId,
            @PathVariable UUID documentId) throws IOException {
        log.info("GET /v1/raw-materials/{}/documents/{}/download", rawMaterialId, documentId);

        RawMaterialDocumentResponse document = rawMaterialDocumentService.findById(rawMaterialId, documentId);
        org.springframework.core.io.Resource resource =
                rawMaterialDocumentService.downloadDocumentAsResource(rawMaterialId, documentId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.documentCore().fileName() + "\"")
                .contentType(MediaType.parseMediaType(document.documentCore().mimeType())).body(resource);
    }

    /**
     * Gets expiration summary for a raw material's documents.
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with expiration summary
     */
    @GetMapping("/expiration-summary")
    public ResponseEntity<ExpirationSummaryResponse> getExpirationSummary(@PathVariable UUID rawMaterialId) {
        log.info("GET /v1/raw-materials/{}/documents/expiration-summary", rawMaterialId);

        ExpirationSummaryResponse response = rawMaterialDocumentService.getExpirationSummary(rawMaterialId);

        return ResponseEntity.ok(response);
    }
}
