package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceDocumentResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceDocumentRequest;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceDocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

/**
 * REST controller for substance document management.
 *
 * <p>
 * Provides API endpoints for attaching and managing documents for substances. All endpoints are prefixed with
 * /v1/substances/{substanceId}/documents.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/documents")
@RequiredArgsConstructor
@Slf4j
public class SubstanceDocumentController {

    private final SubstanceDocumentService substanceDocumentService;

    /**
     * Creates a new substance document.
     *
     * @param substanceId the substance ID
     * @param documentName the document name
     * @param comment optional comment
     * @param file the file to upload
     * @return 201 Created with the created document and Location header
     * @throws IOException if file processing fails
     */
    @PostMapping
    public ResponseEntity<SubstanceDocumentResponse> createDocument(@PathVariable UUID substanceId,
            @RequestParam("documentName") String documentName,
            @RequestParam(value = "comment", required = false) String comment, @RequestParam("file") MultipartFile file)
            throws IOException {
        log.info("POST /v1/substances/{}/documents - Creating document: {}", substanceId, documentName);

        SubstanceDocumentResponse response =
                substanceDocumentService.createDocument(substanceId, documentName, comment, file);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a substance document by ID.
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @return 200 OK with the document
     */
    @GetMapping("/{documentId}")
    public ResponseEntity<SubstanceDocumentResponse> getDocument(@PathVariable UUID substanceId,
            @PathVariable UUID documentId) {
        log.info("GET /v1/substances/{}/documents/{}", substanceId, documentId);

        SubstanceDocumentResponse response = substanceDocumentService.findById(substanceId, documentId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all documents for a substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable pagination parameters
     * @return 200 OK with page of documents
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceDocumentResponse>> getDocuments(@PathVariable UUID substanceId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /v1/substances/{}/documents - Page: {}, Size: {}", substanceId, pageable.getPageNumber(),
                pageable.getPageSize());

        Page<SubstanceDocumentResponse> response = substanceDocumentService.findBySubstanceId(substanceId, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Updates a substance document's metadata.
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @param request the update request
     * @return 200 OK with the updated document
     */
    @PutMapping("/{documentId}")
    public ResponseEntity<SubstanceDocumentResponse> updateDocument(@PathVariable UUID substanceId,
            @PathVariable UUID documentId, @Valid @RequestBody UpdateSubstanceDocumentRequest request) {
        log.info("PUT /v1/substances/{}/documents/{}", substanceId, documentId);

        SubstanceDocumentResponse response = substanceDocumentService.updateDocument(substanceId, documentId,
                request.documentName(), request.comment());

        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a substance document.
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @return 204 No Content
     * @throws IOException if file deletion fails
     */
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID substanceId, @PathVariable UUID documentId)
            throws IOException {
        log.info("DELETE /v1/substances/{}/documents/{}", substanceId, documentId);

        substanceDocumentService.deleteDocument(substanceId, documentId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Downloads a substance document's file content.
     *
     * <p>
     * Returns the file as a Spring Resource for memory-efficient streaming downloads.
     * </p>
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @return 200 OK with file content (streaming)
     * @throws IOException if file cannot be loaded
     */
    @GetMapping("/{documentId}/download")
    public ResponseEntity<org.springframework.core.io.Resource> downloadDocument(@PathVariable UUID substanceId,
            @PathVariable UUID documentId) throws IOException {
        log.info("GET /v1/substances/{}/documents/{}/download", substanceId, documentId);

        SubstanceDocumentResponse document = substanceDocumentService.findById(substanceId, documentId);
        org.springframework.core.io.Resource resource =
                substanceDocumentService.downloadDocumentAsResource(substanceId, documentId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.fileName() + "\"")
                .contentType(MediaType.parseMediaType(document.mimeType())).body(resource);
    }
}
