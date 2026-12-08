package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.document.StorageType;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.document.DocumentCoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Core service for managing DocumentCore entities.
 *
 * <p>
 * Handles file metadata, checksum calculation, and storage abstraction.
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DocumentCoreService {

    private final DocumentCoreRepository documentCoreRepository;
    private final DocumentStorageService documentStorageService;

    /**
     * Creates a new DocumentCore entity with file storage.
     *
     * @param name the document name
     * @param comment optional comment
     * @param file the file to upload
     * @return the created DocumentCore entity
     * @throws IOException if file processing fails
     */
    public DocumentCore createDocument(String name, String comment, MultipartFile file) throws IOException {
        log.debug("Creating document: {}", name);

        // Calculate checksum
        String checksum = calculateChecksum(file);

        // Create DocumentCore entity (let JPA generate ID)
        DocumentCore.DocumentCoreBuilder builder = DocumentCore.builder().name(name).comment(comment)
                .fileName(file.getOriginalFilename()).fileSize(file.getSize()).mimeType(file.getContentType())
                .fileExtension(extractFileExtension(file.getOriginalFilename())).checksum(checksum)
                .storageType(documentStorageService.getStorageType()).storageKey("PLACEHOLDER").isLatest(true);

        // For BLOB storage, store file content in entity
        if (documentStorageService.getStorageType() == StorageType.BLOB) {
            builder.fileContent(file.getBytes());
        }

        DocumentCore documentCore = builder.build();

        // Save entity to get generated ID
        DocumentCore saved = documentCoreRepository.save(documentCore);

        // Update storage key with actual ID
        String storageKey = documentStorageService.storeFile(file, saved.getId());
        saved.setStorageKey(storageKey);

        // Update with correct storage key
        DocumentCore updated = documentCoreRepository.save(saved);
        log.info("Document created with ID: {}", updated.getId());

        return updated;
    }

    /**
     * Updates a DocumentCore entity's metadata.
     *
     * @param documentId the document ID
     * @param name the new name
     * @param comment the new comment
     * @return the updated DocumentCore entity
     */
    public DocumentCore updateDocument(UUID documentId, String name, String comment) {
        log.debug("Updating document: {}", documentId);

        DocumentCore documentCore = documentCoreRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.not.found.by.id", documentId));

        documentCore.setName(name);
        documentCore.setComment(comment);

        DocumentCore updated = documentCoreRepository.save(documentCore);
        log.info("Document updated: {}", documentId);

        return updated;
    }

    /**
     * Finds a DocumentCore by ID.
     *
     * @param documentId the document ID
     * @return the DocumentCore entity
     */
    @Transactional(readOnly = true)
    public DocumentCore findById(UUID documentId) {
        return documentCoreRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.not.found.by.id", documentId));
    }

    /**
     * Deletes a DocumentCore and its file.
     *
     * @param documentId the document ID
     * @throws IOException if file deletion fails
     */
    public void deleteDocument(UUID documentId) throws IOException {
        log.debug("Deleting document: {}", documentId);

        DocumentCore documentCore = findById(documentId);

        // Delete file from storage
        documentStorageService.deleteFile(documentCore.getStorageKey());

        // Delete entity
        documentCoreRepository.delete(documentCore);

        log.info("Document deleted: {}", documentId);
    }

    /**
     * Loads file content from storage as a Resource for streaming.
     *
     * <p>
     * This method returns a Spring Resource for memory-efficient streaming downloads.
     * </p>
     *
     * @param documentId the document ID
     * @return Resource containing the file content
     * @throws IOException if file cannot be loaded
     */
    @Transactional(readOnly = true)
    public Resource loadFileContentAsResource(UUID documentId) throws IOException {
        DocumentCore documentCore = findById(documentId);
        return documentStorageService.loadFileAsResource(documentCore.getStorageKey());
    }

    /**
     * Calculates SHA-256 checksum for a file.
     *
     * @param file the file
     * @return the checksum as hex string
     * @throws IOException if file reading fails
     */
    private String calculateChecksum(MultipartFile file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(file.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 algorithm not available", e);
            throw new IOException("Failed to calculate checksum", e);
        }
    }

    /**
     * Deletes only the file from storage, used when entity is already deleted via cascade.
     *
     * @param documentId the document ID (for logging)
     * @throws IOException if file deletion fails
     */
    public void deleteFileOnly(UUID documentId) throws IOException {
        // Try to find the document to get its storage key
        // If not found (due to cascade delete), we can't delete the file, but that's ok
        // The cascade delete should have already cleaned up the file if properly configured
        try {
            DocumentCore documentCore = findById(documentId);
            documentStorageService.deleteFile(documentCore.getStorageKey());
        } catch (ResourceNotFoundException e) {
            // Document already deleted by cascade, file should have been cleaned up
            log.debug("Document not found for file cleanup (likely already deleted by cascade): {}", documentId);
        }
    }

    /**
     * Extracts file extension from filename.
     *
     * @param filename the filename
     * @return the extension in lowercase, or null
     */
    private String extractFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        }
        return null;
    }
}
