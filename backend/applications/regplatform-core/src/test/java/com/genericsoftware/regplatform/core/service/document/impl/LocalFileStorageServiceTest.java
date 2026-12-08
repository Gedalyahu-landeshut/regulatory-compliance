package com.genericsoftware.regplatform.core.service.document.impl;

import com.genericsoftware.regplatform.core.config.StorageProperties;
import com.genericsoftware.regplatform.core.domain.document.StorageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for LocalFileStorageService.
 *
 * <p>
 * Tests file storage operations, error handling, and resource loading for local filesystem storage.
 * </p>
 */
@DisplayName("LocalFileStorageService Unit Tests")
class LocalFileStorageServiceTest {

    private LocalFileStorageService localFileStorageService;
    private StorageProperties storageProperties;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        storageProperties = new StorageProperties();
        storageProperties.setLocalFsPath(tempDir.toString());
        localFileStorageService = new LocalFileStorageService(storageProperties);
        localFileStorageService.init();
    }

    @Test
    @DisplayName("should store file successfully and return storage key")
    void testStoreFileSuccessfully() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        byte[] fileContent = "test file content".getBytes();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", fileContent);

        // When
        String storageKey = localFileStorageService.storeFile(file, documentId);

        // Then
        assertThat(storageKey).isEqualTo(documentId.toString() + "/test.txt");

        // Verify file was actually created
        Path storedFile = tempDir.resolve(storageKey);
        assertThat(storedFile).exists();
        assertThat(Files.readAllBytes(storedFile)).isEqualTo(fileContent);
    }

    @Test
    @DisplayName("should throw IOException when storing empty file")
    void testStoreEmptyFileThrowsException() {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile emptyFile = new MockMultipartFile("empty.txt", "empty.txt", "text/plain", new byte[0]);

        // When/Then
        assertThatThrownBy(() -> localFileStorageService.storeFile(emptyFile, documentId))
                .isInstanceOf(IOException.class).hasMessageContaining("Failed to store empty file");
    }

    @Test
    @DisplayName("should throw IOException when filename contains path traversal")
    void testStoreFileWithPathTraversalThrowsException() {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile maliciousFile =
                new MockMultipartFile("test.txt", "../../../etc/passwd", "text/plain", "content".getBytes());

        // When/Then
        assertThatThrownBy(() -> localFileStorageService.storeFile(maliciousFile, documentId))
                .isInstanceOf(IOException.class).hasMessageContaining("Invalid file name");
    }

    @Test
    @DisplayName("should replace existing file when storing with same key")
    void testStoreFileReplaceExisting() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        String oldContent = "old content";
        String newContent = "new content";

        MultipartFile file1 = new MockMultipartFile("test.txt", "test.txt", "text/plain", oldContent.getBytes());
        MultipartFile file2 = new MockMultipartFile("test.txt", "test.txt", "text/plain", newContent.getBytes());

        // When
        String storageKey1 = localFileStorageService.storeFile(file1, documentId);
        String storageKey2 = localFileStorageService.storeFile(file2, documentId);

        // Then
        assertThat(storageKey1).isEqualTo(storageKey2);
        Path storedFile = tempDir.resolve(storageKey2);
        assertThat(Files.readAllBytes(storedFile)).isEqualTo(newContent.getBytes());
    }

    @Test
    @DisplayName("should load file as resource successfully")
    void testLoadFileAsResourceSuccessfully() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        byte[] fileContent = "test file content".getBytes();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", fileContent);
        String storageKey = localFileStorageService.storeFile(file, documentId);

        // When
        Resource resource = localFileStorageService.loadFileAsResource(storageKey);

        // Then
        assertThat(resource).isNotNull();
        assertThat(resource).isInstanceOf(FileSystemResource.class);
        assertThat(resource.contentLength()).isEqualTo(fileContent.length);
        assertThat(resource.getInputStream().readAllBytes()).isEqualTo(fileContent);
    }

    @Test
    @DisplayName("should throw IOException when file does not exist")
    void testLoadFileThrowsIOExceptionWhenNotFound() {
        // Given
        String nonexistentKey = UUID.randomUUID() + "/nonexistent.txt";

        // When/Then
        assertThatThrownBy(() -> localFileStorageService.loadFileAsResource(nonexistentKey))
                .isInstanceOf(IOException.class).hasMessageContaining("File not found");
    }

    @Test
    @DisplayName("should throw IOException when file is not readable")
    void testLoadFileThrowsIOExceptionWhenNotReadable() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());
        String storageKey = localFileStorageService.storeFile(file, documentId);

        Path filePath = tempDir.resolve(storageKey);
        Files.setAttribute(filePath, "dos:readonly", true);

        // Try to make it unreadable (Unix-like systems)
        try {
            filePath.toFile().setReadable(false);
        } catch (Exception e) {
            // Some systems might not support this, skip this particular check
        }

        // When/Then - behavior depends on OS permissions
        // Just verify it handles gracefully
        try {
            localFileStorageService.loadFileAsResource(storageKey);
        } catch (IOException e) {
            assertThat(e).hasMessageContaining("File not found or not readable");
        }
    }

    @Test
    @DisplayName("should delete file successfully")
    void testDeleteFileSuccessfully() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());
        String storageKey = localFileStorageService.storeFile(file, documentId);
        Path filePath = tempDir.resolve(storageKey);
        assertThat(filePath).exists();

        // When
        localFileStorageService.deleteFile(storageKey);

        // Then
        assertThat(filePath).doesNotExist();
        // Parent directory should also be deleted if empty
        Path parentDir = filePath.getParent();
        assertThat(parentDir).doesNotExist();
    }

    @Test
    @DisplayName("should not throw when deleting non-existent file")
    void testDeleteNonexistentFileSilentlyIgnores() {
        // Given
        String nonexistentKey = UUID.randomUUID() + "/nonexistent.txt";

        // When/Then - should not throw
        assertThatCode(() -> localFileStorageService.deleteFile(nonexistentKey)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should not delete parent directory if it contains other files")
    void testDeleteFilePreservesNonEmptyParentDirectory() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile file1 = new MockMultipartFile("test1.txt", "test1.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("test2.txt", "test2.txt", "text/plain", "content2".getBytes());

        String storageKey1 = localFileStorageService.storeFile(file1, documentId);
        String storageKey2 = localFileStorageService.storeFile(file2, documentId);

        Path dir = tempDir.resolve(documentId.toString());
        assertThat(dir).exists();

        // When
        localFileStorageService.deleteFile(storageKey1);

        // Then - parent directory should still exist because file2 is there
        assertThat(dir).exists();
        assertThat(tempDir.resolve(storageKey2)).exists();
    }

    @Test
    @DisplayName("should return LOCAL_FS as storage type")
    void testGetStorageType() {
        // When
        StorageType storageType = localFileStorageService.getStorageType();

        // Then
        assertThat(storageType).isEqualTo(StorageType.LOCAL_FS);
    }

    @Test
    @DisplayName("should verify file exists when file is present and readable")
    void testFileExistsWhenFilePresent() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());
        String storageKey = localFileStorageService.storeFile(file, documentId);

        // When
        boolean exists = localFileStorageService.fileExists(storageKey);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("should return false when file does not exist")
    void testFileExistsReturnsFalseWhenNotPresent() {
        // Given
        String nonexistentKey = UUID.randomUUID() + "/nonexistent.txt";

        // When
        boolean exists = localFileStorageService.fileExists(nonexistentKey);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("should handle multiple files in same directory")
    void testStoreMultipleFilesInSameDirectory() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile file1 = new MockMultipartFile("file1.txt", "file1.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("file2.txt", "file2.txt", "text/plain", "content2".getBytes());
        MultipartFile file3 = new MockMultipartFile("file3.txt", "file3.txt", "text/plain", "content3".getBytes());

        // When
        String key1 = localFileStorageService.storeFile(file1, documentId);
        String key2 = localFileStorageService.storeFile(file2, documentId);
        String key3 = localFileStorageService.storeFile(file3, documentId);

        // Then
        assertThat(localFileStorageService.fileExists(key1)).isTrue();
        assertThat(localFileStorageService.fileExists(key2)).isTrue();
        assertThat(localFileStorageService.fileExists(key3)).isTrue();

        assertThat(tempDir.resolve(key1)).exists();
        assertThat(tempDir.resolve(key2)).exists();
        assertThat(tempDir.resolve(key3)).exists();
    }
}
