package com.genericsoftware.regplatform.core.service.document.impl;

import com.genericsoftware.regplatform.core.domain.document.StorageType;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.document.DocumentCoreRepository;
import com.genericsoftware.regplatform.core.service.document.DocumentStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * PostgreSQL BLOB storage implementation for documents.
 *
 * <p>
 * Stores document content directly in the database as binary data. This is the default storage strategy.
 * </p>
 *
 * <p>
 * Enabled when: app.storage.strategy=blob (or not set)
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.storage.strategy", havingValue = "blob", matchIfMissing = true)
public class BlobStorageService implements DocumentStorageService {

    private final DocumentCoreRepository documentCoreRepository;

    @Override
    public String storeFile(MultipartFile file, UUID documentId) throws IOException {
        log.debug("Storing file in database BLOB for document ID: {}", documentId);

        if (file.isEmpty()) {
            throw new IOException("Cannot store empty file");
        }

        // For BLOB storage, the storage key is the document ID itself
        String storageKey = documentId.toString();

        // Note: File content will be set by caller after DocumentCore is created
        // This is handled in DocumentCoreService.createDocument()

        log.info("File stored in database BLOB with key: {}", storageKey);
        return storageKey;
    }

    @Override
    public Resource loadFileAsResource(String storageKey) throws IOException {
        log.debug("Loading file from database BLOB with key: {}", storageKey);

        UUID documentId = UUID.fromString(storageKey);
        var documentCore = documentCoreRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.not.found.by.id", documentId));

        if (documentCore.getFileContent() == null) {
            throw new IOException("File content not found for storage key: " + storageKey);
        }

        log.debug("File loaded from database BLOB, size: {} bytes", documentCore.getFileContent().length);
        return new ByteArrayResource(documentCore.getFileContent());
    }

    @Override
    public void deleteFile(String storageKey) throws IOException {
        log.debug("Deleting file from database BLOB with key: {}", storageKey);

        // For BLOB storage, file content is deleted when the DocumentCore entity is deleted
        // No separate file system cleanup needed

        log.info("File marked for deletion in database BLOB: {}", storageKey);
    }

    @Override
    public StorageType getStorageType() {
        return StorageType.BLOB;
    }

    @Override
    public boolean fileExists(String storageKey) {
        try {
            UUID documentId = UUID.fromString(storageKey);
            return documentCoreRepository.findById(documentId).map(doc -> doc.getFileContent() != null).orElse(false);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid storage key format: {}", storageKey);
            return false;
        }
    }
}
