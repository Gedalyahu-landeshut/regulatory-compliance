package com.genericsoftware.regplatform.core.domain.document;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enum representing the different storage backends for documents.
 *
 * @since 1.0
 */
@Getter
@RequiredArgsConstructor
public enum StorageType {
    BLOB("PostgreSQL BLOB storage"), LOCAL_FS("Local filesystem storage"), S3("AWS S3 storage");

    private final String description;
}
