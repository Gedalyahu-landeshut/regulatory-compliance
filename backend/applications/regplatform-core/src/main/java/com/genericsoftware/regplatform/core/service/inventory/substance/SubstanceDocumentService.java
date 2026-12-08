package com.genericsoftware.regplatform.core.service.inventory.substance;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceDocument;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceDocumentResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceDocumentMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceDocumentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Service for managing substance documents.
 *
 * <p>
 * Provides CRUD operations for attaching documents to substances.
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubstanceDocumentService {

    private final SubstanceDocumentRepository substanceDocumentRepository;
    private final DocumentCoreService documentCoreService;
    private final SubstanceRepository substanceRepository;

    /**
     * Creates a new substance document.
     *
     * @param substanceId the substance ID
     * @param documentName the document name
     * @param comment optional comment
     * @param file the file to upload
     * @return the created SubstanceDocumentResponse
     * @throws IOException if file processing fails
     */
    public SubstanceDocumentResponse createDocument(UUID substanceId, String documentName, String comment,
            MultipartFile file) throws IOException {
        log.debug("Creating document for substance: {}", substanceId);

        // Validate that substance exists
        if (!substanceRepository.existsById(substanceId)) {
            throw new ResourceNotFoundException("exception.substance.not.found.by.id", substanceId);
        }

        // Create DocumentCore
        DocumentCore documentCore = documentCoreService.createDocument(documentName, null, file);

        // Create SubstanceDocument
        SubstanceDocument substanceDocument = SubstanceDocument.builder().substanceId(substanceId)
                .documentCore(documentCore).comment(comment).build();

        SubstanceDocument saved = substanceDocumentRepository.save(substanceDocument);
        log.info("Document created for substance: {}, document ID: {}", substanceId, saved.getId());

        return SubstanceDocumentMapper.toResponse(saved);
    }

    /**
     * Finds a substance document by ID.
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @return the SubstanceDocumentResponse
     */
    @Transactional(readOnly = true)
    public SubstanceDocumentResponse findById(UUID substanceId, UUID documentId) {
        log.debug("Finding document {} for substance {}", documentId, substanceId);

        SubstanceDocument substanceDocument =
                substanceDocumentRepository.findByIdAndSubstanceId(documentId, substanceId)
                        .orElseThrow(() -> new ResourceNotFoundException("exception.substance.document.not.found",
                                substanceId, documentId));

        return SubstanceDocumentMapper.toResponse(substanceDocument);
    }

    /**
     * Finds all documents for a substance with pagination.
     *
     * @param substanceId the substance ID
     * @param pageable pagination parameters
     * @return page of SubstanceDocumentResponse
     */
    @Transactional(readOnly = true)
    public Page<SubstanceDocumentResponse> findBySubstanceId(UUID substanceId, Pageable pageable) {
        log.debug("Finding documents for substance: {}", substanceId);

        Page<SubstanceDocument> documents = substanceDocumentRepository.findBySubstanceId(substanceId, pageable);

        return documents.map(SubstanceDocumentMapper::toResponse);
    }

    /**
     * Updates a substance document's metadata.
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @param documentName the new document name
     * @param comment the new comment
     * @return the updated SubstanceDocumentResponse
     */
    public SubstanceDocumentResponse updateDocument(UUID substanceId, UUID documentId, String documentName,
            String comment) {
        log.debug("Updating document {} for substance {}", documentId, substanceId);

        SubstanceDocument substanceDocument =
                substanceDocumentRepository.findByIdAndSubstanceId(documentId, substanceId)
                        .orElseThrow(() -> new ResourceNotFoundException("exception.substance.document.not.found",
                                substanceId, documentId));

        // Update DocumentCore
        documentCoreService.updateDocument(substanceDocument.getDocumentCore().getId(), documentName, null);

        // Update SubstanceDocument
        substanceDocument.setComment(comment);

        SubstanceDocument updated = substanceDocumentRepository.save(substanceDocument);
        log.info("Document updated: {}", documentId);

        return SubstanceDocumentMapper.toResponse(updated);
    }

    /**
     * Deletes a substance document.
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @throws IOException if file deletion fails
     */
    public void deleteDocument(UUID substanceId, UUID documentId) throws IOException {
        log.debug("Deleting document {} for substance {}", documentId, substanceId);

        SubstanceDocument substanceDocument =
                substanceDocumentRepository.findByIdAndSubstanceId(documentId, substanceId)
                        .orElseThrow(() -> new ResourceNotFoundException("exception.substance.document.not.found",
                                substanceId, documentId));

        UUID documentCoreId = substanceDocument.getDocumentCore().getId();

        // Delete SubstanceDocument (cascade = CascadeType.ALL will automatically delete DocumentCore)
        substanceDocumentRepository.delete(substanceDocument);

        // Delete file from storage (document was deleted by cascade, so we only delete the file)
        documentCoreService.deleteFileOnly(documentCoreId);

        log.info("Document deleted: {}", documentId);
    }

    /**
     * Downloads substance document content as a Resource for streaming.
     *
     * <p>
     * This method returns a Spring Resource for memory-efficient streaming downloads.
     * </p>
     *
     * @param substanceId the substance ID
     * @param documentId the document ID
     * @return Resource containing the file content
     * @throws IOException if file cannot be loaded
     */
    @Transactional(readOnly = true)
    public Resource downloadDocumentAsResource(UUID substanceId, UUID documentId) throws IOException {
        log.debug("Downloading document {} for substance {}", documentId, substanceId);

        SubstanceDocument substanceDocument =
                substanceDocumentRepository.findByIdAndSubstanceId(documentId, substanceId)
                        .orElseThrow(() -> new ResourceNotFoundException("exception.substance.document.not.found",
                                substanceId, documentId));

        return documentCoreService.loadFileContentAsResource(substanceDocument.getDocumentCore().getId());
    }
}
