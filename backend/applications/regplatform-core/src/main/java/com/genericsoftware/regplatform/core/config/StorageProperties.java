package com.genericsoftware.regplatform.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for document storage.
 *
 * <p>
 * Binds application properties with prefix "app.storage" to this class. Supports configuration for different storage
 * backends (BLOB, local filesystem, S3).
 * </p>
 *
 * <p>
 * Example application.yaml:
 * </p>
 * 
 * <pre>
 * app:
 *   storage:
 *     strategy: blob  # Options: blob (default), local_fs, s3
 *     local-fs-path: /var/regplatform/documents  # Required for local_fs strategy
 * </pre>
 *
 * @since 1.0
 */
@Configuration
@ConfigurationProperties(prefix = "app.storage")
@Data
public class StorageProperties {

    /**
     * Storage strategy to use. Options: blob (default), local_fs, s3
     */
    private String strategy = "blob";

    /**
     * Local filesystem path for storing documents. Required when strategy is "local_fs".
     */
    private String localFsPath = "/tmp/regplatform/documents";
}
