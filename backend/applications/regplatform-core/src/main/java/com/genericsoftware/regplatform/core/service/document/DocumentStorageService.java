package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.domain.document.StorageType;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Interface for document storage operations.
 *
 * <p>
 * Provides abstraction for different storage backends (BLOB, local filesystem, S3, etc.).
 * </p>
 *
 * @since 1.0
 */
public interface DocumentStorageService {

    /**
     * Stores a file and returns the storage key.
     *
     * @param file the file to store
     * @param documentId the document ID
     * @return the storage key for retrieving the file
     * @throws IOException if storage fails
     */
    String storeFile(MultipartFile file, UUID documentId) throws IOException;

    /**
     * Loads a file from storage as a Spring Resource for streaming downloads.
     *
     * <p>
     * This method is memory-efficient and supports files of any size through streaming.
     * </p>
     *
     * @param storageKey the storage key
     * @return Resource containing the file content for streaming
     * @throws IOException if file cannot be loaded
     */
    Resource loadFileAsResource(String storageKey) throws IOException;

    /**
     * Deletes a file from storage.
     *
     * @param storageKey the storage key
     * @throws IOException if file cannot be deleted
     */
    void deleteFile(String storageKey) throws IOException;

    /**
     * Gets the storage type of this implementation.
     *
     * @return the storage type
     */
    StorageType getStorageType();

    /**
     * Checks if a file exists in storage.
     *
     * @param storageKey the storage key
     * @return true if file exists
     */
    boolean fileExists(String storageKey);
}
