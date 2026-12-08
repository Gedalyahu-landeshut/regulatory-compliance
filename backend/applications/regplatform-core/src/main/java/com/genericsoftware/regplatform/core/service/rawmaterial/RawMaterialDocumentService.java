package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.rawmaterial.DocumentStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDocument;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Language;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.DocumentType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.ExpirationSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDocumentSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDocumentRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialDocumentMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDocumentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.LanguageRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.DocumentTypeRepository;
import com.genericsoftware.regplatform.core.repository.specification.RawMaterialDocumentSpecification;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import com.genericsoftware.regplatform.core.service.document.DocumentStatusCalculatorService;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Service for managing raw material documents.
 *
 * <p>
 * Provides advanced document management for raw materials including expiration tracking, status management, and dynamic
 * search.
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialDocumentService {

    private final RawMaterialDocumentRepository rawMaterialDocumentRepository;
    private final DocumentCoreService documentCoreService;
    private final DocumentTypeRepository documentTypeRepository;
    private final LanguageRepository languageRepository;
    private final DocumentStatusCalculatorService statusCalculator;

    private static final int EXPIRING_SOON_THRESHOLD_DAYS = 30;

    /**
     * Creates a new raw material document.
     *
     * @param rawMaterialId the raw material ID
     * @param documentName the document name
     * @param documentTypeId the document type ID
     * @param languageCode the language code
     * @param documentDate the document date
     * @param documentExpirationDate the document expiration date
     * @param documentRequestDate the document request date
     * @param comment optional comment
     * @param file the file to upload
     * @return the created RawMaterialDocumentResponse
     * @throws IOException if file processing fails
     */
    public RawMaterialDocumentResponse createDocument(UUID rawMaterialId, String documentName, UUID documentTypeId,
            String languageCode, LocalDate documentDate, LocalDate documentExpirationDate,
            LocalDate documentRequestDate, String comment, MultipartFile file) throws IOException {
        log.debug("Creating document for raw material: {}", rawMaterialId);

        // Validate document type
        DocumentType documentType = documentTypeRepository.findById(documentTypeId).orElseThrow(
                () -> new ResourceNotFoundException("exception.document.type.not.found.by.id", documentTypeId));

        // Validate language
        Language language = languageRepository.findById(languageCode)
                .orElseThrow(() -> new ResourceNotFoundException("exception.language.not.found.by.code", languageCode));

        // Create DocumentCore
        DocumentCore documentCore = documentCoreService.createDocument(documentName, comment, file);

        // Calculate status using DocumentStatusCalculatorService
        DocumentStatus status = statusCalculator.calculateStatus(documentExpirationDate);

        // Create RawMaterialDocument
        RawMaterialDocument rawMaterialDocument = RawMaterialDocument.builder().rawMaterialId(rawMaterialId)
                .documentCore(documentCore).documentType(documentType).language(language).documentDate(documentDate)
                .documentExpirationDate(documentExpirationDate).documentRequestDate(documentRequestDate)
                .comment(comment).status(status).build();

        RawMaterialDocument saved = rawMaterialDocumentRepository.save(rawMaterialDocument);
        log.info("Document created for raw material: {}, document ID: {}", rawMaterialId, saved.getId());

        return RawMaterialDocumentMapper.toResponse(saved);
    }

    /**
     * Finds a raw material document by ID.
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @return the RawMaterialDocumentResponse
     */
    @Transactional(readOnly = true)
    public RawMaterialDocumentResponse findById(UUID rawMaterialId, UUID documentId) {
        log.debug("Finding document {} for raw material {}", documentId, rawMaterialId);

        RawMaterialDocument document = rawMaterialDocumentRepository.findByIdAndRawMaterialId(documentId, rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.document.not.found",
                        rawMaterialId, documentId));

        return RawMaterialDocumentMapper.toResponse(document);
    }

    /**
     * Finds all documents for a raw material with pagination.
     *
     * @param rawMaterialId the raw material ID
     * @param pageable pagination parameters
     * @return page of RawMaterialDocumentResponse
     */
    @Transactional(readOnly = true)
    public Page<RawMaterialDocumentResponse> findByRawMaterialId(UUID rawMaterialId, Pageable pageable) {
        log.debug("Finding documents for raw material: {}", rawMaterialId);

        Page<RawMaterialDocument> documents =
                rawMaterialDocumentRepository.findByRawMaterialId(rawMaterialId, pageable);

        return documents.map(RawMaterialDocumentMapper::toResponse);
    }

    /**
     * Searches raw material documents with dynamic criteria.
     *
     * @param criteria the search criteria
     * @param pageable pagination parameters
     * @return page of RawMaterialDocumentResponse
     */
    @Transactional(readOnly = true)
    public Page<RawMaterialDocumentResponse> searchDocuments(RawMaterialDocumentSearchCriteria criteria,
            Pageable pageable) {
        log.debug("Searching documents with criteria: {}", criteria);

        Specification<RawMaterialDocument> spec = RawMaterialDocumentSpecification.withCriteria(criteria);
        Page<RawMaterialDocument> documents = rawMaterialDocumentRepository.findAll(spec, pageable);

        return documents.map(RawMaterialDocumentMapper::toResponse);
    }

    /**
     * Updates a raw material document's metadata.
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @param request the update request
     * @return the updated RawMaterialDocumentResponse
     */
    public RawMaterialDocumentResponse updateDocument(UUID rawMaterialId, UUID documentId,
            UpdateRawMaterialDocumentRequest request) {
        log.debug("Updating document {} for raw material {}", documentId, rawMaterialId);

        RawMaterialDocument document = rawMaterialDocumentRepository.findByIdAndRawMaterialId(documentId, rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.document.not.found",
                        rawMaterialId, documentId));

        // Update DocumentCore if name is provided
        request.documentName()
                .ifPresent(name -> documentCoreService.updateDocument(document.getDocumentCore().getId(), name, null));

        // Update document type if provided
        request.documentTypeId().ifPresent(typeId -> {
            DocumentType documentType = documentTypeRepository.findById(typeId).orElseThrow(
                    () -> new ResourceNotFoundException("exception.document.type.not.found.by.id", typeId));
            document.setDocumentType(documentType);
        });

        // Update language if provided
        request.languageCode().ifPresent(langCode -> {
            Language language = languageRepository.findById(langCode)
                    .orElseThrow(() -> new ResourceNotFoundException("exception.language.not.found.by.code", langCode));
            document.setLanguage(language);
        });

        // Update dates
        request.documentDate().ifPresent(document::setDocumentDate);
        request.documentExpirationDate().ifPresent(expirationDate -> {
            document.setDocumentExpirationDate(expirationDate);
            // Recalculate status when expiration date changes using DocumentStatusCalculatorService
            DocumentStatus newStatus = statusCalculator.calculateStatus(expirationDate);
            document.setStatus(newStatus);
        });
        request.documentRequestDate().ifPresent(document::setDocumentRequestDate);

        // Update comment
        request.comment().ifPresent(document::setComment);

        // Update status if explicitly provided
        request.status().ifPresent(document::setStatus);

        RawMaterialDocument updated = rawMaterialDocumentRepository.save(document);
        log.info("Document updated: {}", documentId);

        return RawMaterialDocumentMapper.toResponse(updated);
    }

    /**
     * Deletes a raw material document.
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @throws IOException if file deletion fails
     */
    public void deleteDocument(UUID rawMaterialId, UUID documentId) throws IOException {
        log.debug("Deleting document {} for raw material {}", documentId, rawMaterialId);

        RawMaterialDocument document = rawMaterialDocumentRepository.findByIdAndRawMaterialId(documentId, rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.document.not.found",
                        rawMaterialId, documentId));

        UUID documentCoreId = document.getDocumentCore().getId();

        // Delete RawMaterialDocument (cascade = CascadeType.ALL will automatically delete DocumentCore)
        rawMaterialDocumentRepository.delete(document);

        // Delete file from storage (document was deleted by cascade, so we only delete the file)
        documentCoreService.deleteFileOnly(documentCoreId);

        log.info("Document deleted: {}", documentId);
    }

    /**
     * Downloads raw material document content as a Resource for streaming.
     *
     * <p>
     * This method returns a Spring Resource for memory-efficient streaming downloads.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param documentId the document ID
     * @return Resource containing the file content
     * @throws IOException if file cannot be loaded
     */
    @Transactional(readOnly = true)
    public Resource downloadDocumentAsResource(UUID rawMaterialId, UUID documentId) throws IOException {
        log.debug("Downloading document {} for raw material {}", documentId, rawMaterialId);

        RawMaterialDocument document = rawMaterialDocumentRepository.findByIdAndRawMaterialId(documentId, rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.document.not.found",
                        rawMaterialId, documentId));

        return documentCoreService.loadFileContentAsResource(document.getDocumentCore().getId());
    }

    /**
     * Gets expiration summary for a raw material's documents.
     *
     * @param rawMaterialId the raw material ID
     * @return the ExpirationSummaryResponse
     */
    @Transactional(readOnly = true)
    public ExpirationSummaryResponse getExpirationSummary(UUID rawMaterialId) {
        log.debug("Getting expiration summary for raw material: {}", rawMaterialId);

        LocalDate today = DateTimeUtils.today();
        LocalDate thresholdDate = today.plusDays(EXPIRING_SOON_THRESHOLD_DAYS);

        long totalDocuments = rawMaterialDocumentRepository.countByRawMaterialId(rawMaterialId);
        long expiredCount = rawMaterialDocumentRepository.countExpiredDocuments(rawMaterialId, today);
        long expiringSoonCount =
                rawMaterialDocumentRepository.countExpiringSoonDocuments(rawMaterialId, today, thresholdDate);
        long activeCount = totalDocuments - expiredCount - expiringSoonCount;

        return new ExpirationSummaryResponse(totalDocuments, expiredCount, expiringSoonCount, activeCount,
                EXPIRING_SOON_THRESHOLD_DAYS);
    }

    /**
     * Recalculates and updates status for all raw material documents.
     *
     * <p>
     * This method is typically invoked by a scheduled job to batch-process all documents and update their statuses
     * based on current expiration dates. Processing is done in batches to optimize memory usage with large datasets.
     * </p>
     *
     * @param batchSize the number of documents to process per batch
     * @return a summary object containing totalProcessed and statusChanges counts
     * @since 1.0
     */
    public DocumentStatusRecalculationSummary recalculateAllDocumentStatuses(int batchSize) {
        log.info("Starting batch recalculation of document statuses");

        long totalProcessed = 0;
        long statusChanges = 0;
        int pageNumber = 0;

        // Fetch and process all documents in batches
        Pageable pageable = PageRequest.of(pageNumber, batchSize);
        Page<RawMaterialDocument> page = rawMaterialDocumentRepository.findAll(pageable);

        while (!page.isEmpty()) {
            for (RawMaterialDocument document : page.getContent()) {
                DocumentStatus oldStatus = document.getStatus();
                DocumentStatus newStatus = statusCalculator.calculateStatus(document.getDocumentExpirationDate());

                if (!oldStatus.equals(newStatus)) {
                    document.setStatus(newStatus);
                    rawMaterialDocumentRepository.save(document);
                    statusChanges++;

                    log.debug("Updated document {} status from {} to {}", document.getId(), oldStatus, newStatus);
                }

                totalProcessed++;
            }

            // Log progress every batch
            log.info("Processed {} documents, {} status changes", totalProcessed, statusChanges);

            // Fetch next batch if available
            if (!page.hasNext()) {
                break;
            }

            pageNumber++;
            pageable = PageRequest.of(pageNumber, batchSize);
            page = rawMaterialDocumentRepository.findAll(pageable);
        }

        log.info("Batch recalculation completed. Total: {}, Changes: {}", totalProcessed, statusChanges);
        return new DocumentStatusRecalculationSummary(totalProcessed, statusChanges);
    }

    /**
     * Calculates document status based on expiration date.
     *
     * @param expirationDate the expiration date
     * @return the calculated DocumentStatus
     */
    private DocumentStatus calculateStatus(LocalDate expirationDate) {
        if (expirationDate == null) {
            return DocumentStatus.ACTIVE;
        }

        LocalDate today = DateTimeUtils.today();
        LocalDate thresholdDate = today.plusDays(EXPIRING_SOON_THRESHOLD_DAYS);

        if (expirationDate.isBefore(today)) {
            return DocumentStatus.EXPIRED;
        } else if (expirationDate.isBefore(thresholdDate)) {
            return DocumentStatus.EXPIRING_SOON;
        } else {
            return DocumentStatus.ACTIVE;
        }
    }

    /**
     * Summary of document status recalculation results.
     *
     * @param totalProcessed total number of documents processed
     * @param statusChanges number of documents with status changes
     * @since 1.0
     */
    public record DocumentStatusRecalculationSummary(long totalProcessed, long statusChanges) {
    }
}
