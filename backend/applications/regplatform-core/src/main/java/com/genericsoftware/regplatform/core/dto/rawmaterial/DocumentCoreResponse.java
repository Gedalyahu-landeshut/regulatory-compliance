package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.domain.document.StorageType;

import java.util.UUID;

/**
 * Response DTO for document core.
 *
 * @param id the unique identifier
 * @param name the name of the document
 * @param comment optional comment
 * @param fileName the original file name
 * @param fileSize the file size in bytes
 * @param mimeType the MIME type
 * @param fileExtension the file extension
 * @param checksum the file checksum (SHA-256)
 * @param storageType the storage type
 * @param storageKey the storage key/path
 * @param version the version number
 * @param isLatest whether this is the latest version
 * @since 1.0
 */
public record DocumentCoreResponse(UUID id, String name, String comment, String fileName, Long fileSize,
        String mimeType, String fileExtension, String checksum, StorageType storageType, String storageKey,
        Integer version, Boolean isLatest) {
}
