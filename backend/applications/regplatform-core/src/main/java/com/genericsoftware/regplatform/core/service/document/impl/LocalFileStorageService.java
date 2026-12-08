package com.genericsoftware.regplatform.core.service.document.impl;

import com.genericsoftware.regplatform.core.config.StorageProperties;
import com.genericsoftware.regplatform.core.domain.document.StorageType;
import com.genericsoftware.regplatform.core.service.document.DocumentStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Local filesystem storage implementation for documents.
 *
 * <p>
 * Stores document content in the local filesystem under a configured directory. Files are organized by document ID.
 * </p>
 *
 * <p>
 * Enabled when: app.storage.strategy=local_fs
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.storage.strategy", havingValue = "local_fs")
public class LocalFileStorageService implements DocumentStorageService {

    private final StorageProperties storageProperties;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(storageProperties.getLocalFsPath());
        try {
            Files.createDirectories(rootLocation);
            log.info("Local file storage initialized at: {}", rootLocation.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to initialize local file storage directory", e);
            throw new RuntimeException("Could not initialize storage directory", e);
        }
    }

    @Override
    public String storeFile(MultipartFile file, UUID documentId) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Failed to store empty file");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.contains("..")) {
            throw new IOException("Invalid file name: " + originalFilename);
        }

        // Create a unique storage key: documentId/originalFilename
        String storageKey = documentId.toString() + "/" + originalFilename;
        Path destinationDir = rootLocation.resolve(documentId.toString());
        Files.createDirectories(destinationDir);

        Path destinationFile = rootLocation.resolve(storageKey);

        log.debug("Storing file to local filesystem: {}", destinationFile);

        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
        }

        log.info("File stored in local filesystem with key: {}", storageKey);
        return storageKey;
    }

    @Override
    public Resource loadFileAsResource(String storageKey) throws IOException {
        Path file = rootLocation.resolve(storageKey);

        if (!Files.exists(file) || !Files.isReadable(file)) {
            throw new IOException("File not found or not readable: " + storageKey);
        }

        log.debug("Loading file from local filesystem: {}", file);
        return new FileSystemResource(file);
    }

    @Override
    public void deleteFile(String storageKey) throws IOException {
        Path file = rootLocation.resolve(storageKey);

        if (Files.exists(file)) {
            log.debug("Deleting file from local filesystem: {}", file);
            Files.delete(file);

            // Clean up empty parent directory if exists
            Path parentDir = file.getParent();
            if (parentDir != null && Files.exists(parentDir) && Files.isDirectory(parentDir)) {
                try (var stream = Files.list(parentDir)) {
                    if (stream.findAny().isEmpty()) {
                        Files.delete(parentDir);
                        log.debug("Deleted empty directory: {}", parentDir);
                    }
                }
            }

            log.info("File deleted from local filesystem: {}", storageKey);
        } else {
            log.warn("File not found for deletion: {}", storageKey);
        }
    }

    @Override
    public StorageType getStorageType() {
        return StorageType.LOCAL_FS;
    }

    @Override
    public boolean fileExists(String storageKey) {
        Path file = rootLocation.resolve(storageKey);
        return Files.exists(file) && Files.isReadable(file);
    }
}
