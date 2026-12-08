package com.genericsoftware.regplatform.core.service.document.impl;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.document.StorageType;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.document.DocumentCoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BlobStorageService.
 *
 * <p>
 * Tests file storage operations, error handling, and resource loading for BLOB storage.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BlobStorageService Unit Tests")
class BlobStorageServiceTest {

    private BlobStorageService blobStorageService;

    @Mock
    private DocumentCoreRepository documentCoreRepository;

    @BeforeEach
    void setUp() {
        blobStorageService = new BlobStorageService(documentCoreRepository);
    }

    @Test
    @DisplayName("should store file successfully and return storage key")
    void testStoreFileSuccessfully() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "test content".getBytes());

        // When
        String storageKey = blobStorageService.storeFile(file, documentId);

        // Then
        assertThat(storageKey).isEqualTo(documentId.toString());
        verify(documentCoreRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw IOException when storing empty file")
    void testStoreEmptyFileThrowsException() {
        // Given
        UUID documentId = UUID.randomUUID();
        MultipartFile emptyFile = new MockMultipartFile("empty.txt", "empty.txt", "text/plain", new byte[0]);

        // When/Then
        assertThatThrownBy(() -> blobStorageService.storeFile(emptyFile, documentId)).isInstanceOf(IOException.class)
                .hasMessageContaining("Cannot store empty file");
    }

    @Test
    @DisplayName("should load file as resource when content exists")
    void testLoadFileAsResourceSuccessfully() throws IOException {
        // Given
        UUID documentId = UUID.randomUUID();
        String storageKey = documentId.toString();
        byte[] fileContent = "test file content".getBytes();

        DocumentCore documentCore = DocumentCore.builder().id(documentId).name("test.txt").fileName("test.txt")
                .fileSize((long) fileContent.length).mimeType("text/plain").storageType(StorageType.BLOB)
                .storageKey(storageKey).fileContent(fileContent).build();

        when(documentCoreRepository.findById(documentId)).thenReturn(Optional.of(documentCore));

        // When
        Resource resource = blobStorageService.loadFileAsResource(storageKey);

        // Then
        assertThat(resource).isNotNull();
        assertThat(resource).isInstanceOf(ByteArrayResource.class);
        assertThat(resource.contentLength()).isEqualTo(fileContent.length);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when document not found")
    void testLoadFileThrowsNotFoundWhenDocumentNotExists() {
        // Given
        UUID documentId = UUID.randomUUID();
        String storageKey = documentId.toString();
        when(documentCoreRepository.findById(documentId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> blobStorageService.loadFileAsResource(storageKey))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("should throw IOException when file content is null")
    void testLoadFileThrowsIOExceptionWhenContentNull() {
        // Given
        UUID documentId = UUID.randomUUID();
        String storageKey = documentId.toString();

        DocumentCore documentCore = DocumentCore.builder().id(documentId).name("test.txt").fileName("test.txt")
                .mimeType("text/plain").storageType(StorageType.BLOB).storageKey(storageKey).fileContent(null).build();

        when(documentCoreRepository.findById(documentId)).thenReturn(Optional.of(documentCore));

        // When/Then
        assertThatThrownBy(() -> blobStorageService.loadFileAsResource(storageKey)).isInstanceOf(IOException.class)
                .hasMessageContaining("File content not found");
    }

    @Test
    @DisplayName("should delete file successfully (no-op for BLOB)")
    void testDeleteFileSuccessfully() throws IOException {
        // Given
        String storageKey = UUID.randomUUID().toString();

        // When/Then - should not throw
        assertThatCode(() -> blobStorageService.deleteFile(storageKey)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should return BLOB as storage type")
    void testGetStorageType() {
        // When
        StorageType storageType = blobStorageService.getStorageType();

        // Then
        assertThat(storageType).isEqualTo(StorageType.BLOB);
    }

    @Test
    @DisplayName("should check if file exists when document exists with content")
    void testFileExistsWhenDocumentHasContent() {
        // Given
        UUID documentId = UUID.randomUUID();
        String storageKey = documentId.toString();

        DocumentCore documentCore =
                DocumentCore.builder().id(documentId).name("test.txt").fileContent("test content".getBytes()).build();

        when(documentCoreRepository.findById(documentId)).thenReturn(Optional.of(documentCore));

        // When
        boolean exists = blobStorageService.fileExists(storageKey);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("should return false when file does not exist")
    void testFileExistsReturnsFalseWhenDocumentNotFound() {
        // Given
        UUID documentId = UUID.randomUUID();
        String storageKey = documentId.toString();
        when(documentCoreRepository.findById(documentId)).thenReturn(Optional.empty());

        // When
        boolean exists = blobStorageService.fileExists(storageKey);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("should return false when file content is null")
    void testFileExistsReturnsFalseWhenContentNull() {
        // Given
        UUID documentId = UUID.randomUUID();
        String storageKey = documentId.toString();

        DocumentCore documentCore = DocumentCore.builder().id(documentId).name("test.txt").fileContent(null).build();

        when(documentCoreRepository.findById(documentId)).thenReturn(Optional.of(documentCore));

        // When
        boolean exists = blobStorageService.fileExists(storageKey);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("should handle invalid UUID format in storage key gracefully")
    void testFileExistsHandlesInvalidUUID() {
        // Given
        String invalidStorageKey = "not-a-valid-uuid";

        // When
        boolean exists = blobStorageService.fileExists(invalidStorageKey);

        // Then
        assertThat(exists).isFalse();
        verify(documentCoreRepository, never()).findById(any());
    }
}
