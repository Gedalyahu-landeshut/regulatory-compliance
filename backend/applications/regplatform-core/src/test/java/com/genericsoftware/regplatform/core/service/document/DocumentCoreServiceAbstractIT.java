package com.genericsoftware.regplatform.core.service.document;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.document.StorageType;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.document.DocumentCoreRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Abstract base class for DocumentCoreService integration tests.
 *
 * <p>
 * Tests file persistence, checksum calculation, metadata handling, and resource loading with real database persistence.
 * No mocking - uses real Spring beans and database.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("DocumentCoreService Integration Tests")
@Transactional
abstract class DocumentCoreServiceAbstractIT {

    @Autowired
    protected DocumentCoreService documentCoreService;

    @Autowired
    protected DocumentCoreRepository documentCoreRepository;

    @AfterEach
    void tearDown() {
        documentCoreRepository.deleteAll();
    }

    @Test
    @DisplayName("createDocument should persist file content to BLOB storage")
    void testCreateDocument_persistsFileContentToBlob() throws IOException {
        // Given
        String documentName = "Test Document";
        String comment = "Test comment";
        byte[] fileContent = "This is test file content for BLOB storage".getBytes();
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", fileContent);

        // When
        DocumentCore created = documentCoreService.createDocument(documentName, comment, file);

        // Then
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo(documentName);
        assertThat(created.getComment()).isEqualTo(comment);
        assertThat(created.getFileName()).isEqualTo("test.txt");
        assertThat(created.getFileSize()).isEqualTo(fileContent.length);
        assertThat(created.getMimeType()).isEqualTo("text/plain");
        assertThat(created.getStorageType()).isEqualTo(StorageType.BLOB);
        assertThat(created.getFileContent()).isEqualTo(fileContent);

        // Verify persistence
        DocumentCore retrieved = documentCoreRepository.findById(created.getId()).orElseThrow();
        assertThat(retrieved.getFileContent()).isEqualTo(fileContent);
    }

    @Test
    @DisplayName("createDocument should calculate SHA-256 checksum correctly")
    void testCreateDocument_calculatesChecksumCorrectly() throws IOException {
        // Given
        byte[] fileContent = "Content for checksum calculation".getBytes();
        MultipartFile file = new MockMultipartFile("checksum.txt", "checksum.txt", "text/plain", fileContent);

        // When
        DocumentCore created = documentCoreService.createDocument("Checksum Test", null, file);

        // Then
        assertThat(created.getChecksum()).isNotNull();
        assertThat(created.getChecksum()).hasSize(64); // SHA-256 hex is 64 chars
        assertThat(created.getChecksum()).matches("[a-f0-9]{64}");

        // Verify checksum is persisted
        DocumentCore retrieved = documentCoreRepository.findById(created.getId()).orElseThrow();
        assertThat(retrieved.getChecksum()).isEqualTo(created.getChecksum());
    }

    @Test
    @DisplayName("createDocument should save metadata correctly")
    void testCreateDocument_savesMetadataCorrectly() throws IOException {
        // Given
        String fileName = "document.pdf";
        byte[] fileContent = new byte[] {0x25, 0x50, 0x44, 0x46}; // PDF header
        MultipartFile file = new MockMultipartFile(fileName, fileName, "application/pdf", fileContent);

        // When
        DocumentCore created = documentCoreService.createDocument("PDF Doc", "Important PDF", file);

        // Then
        assertThat(created.getFileName()).isEqualTo(fileName);
        assertThat(created.getFileSize()).isEqualTo(4L);
        assertThat(created.getMimeType()).isEqualTo("application/pdf");
        assertThat(created.getFileExtension()).isEqualTo("pdf");
        assertThat(created.getVersion()).isEqualTo(1);
        assertThat(created.getIsLatest()).isTrue();
    }

    @Test
    @DisplayName("loadFileContentAsResource should return correct Resource with file content")
    void testLoadFileContentAsResource_returnsCorrectContent() throws IOException {
        // Given
        byte[] fileContent = "Resource loading test content".getBytes();
        MultipartFile file = new MockMultipartFile("resource.txt", "resource.txt", "text/plain", fileContent);
        DocumentCore created = documentCoreService.createDocument("Resource Test", null, file);

        // When
        Resource resource = documentCoreService.loadFileContentAsResource(created.getId());

        // Then
        assertThat(resource).isNotNull();
        assertThat(resource.contentLength()).isEqualTo(fileContent.length);
        assertThat(resource.getInputStream().readAllBytes()).isEqualTo(fileContent);
    }

    @Test
    @DisplayName("loadFileContentAsResource should throw ResourceNotFoundException when document missing")
    void testLoadFileContentAsResource_throwsNotFound_whenDocumentMissing() {
        // Given
        UUID nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        // When/Then
        assertThatThrownBy(() -> documentCoreService.loadFileContentAsResource(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("updateDocument should update name and comment")
    void testUpdateDocument_updatesNameAndComment() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("original.txt", "original.txt", "text/plain", "content".getBytes());
        DocumentCore created = documentCoreService.createDocument("Original Name", "Original Comment", file);

        // When
        DocumentCore updated = documentCoreService.updateDocument(created.getId(), "Updated Name", "Updated Comment");

        // Then
        assertThat(updated.getName()).isEqualTo("Updated Name");
        assertThat(updated.getComment()).isEqualTo("Updated Comment");
        assertThat(updated.getFileName()).isEqualTo("original.txt"); // File metadata unchanged
        assertThat(updated.getFileContent()).isEqualTo("content".getBytes()); // File content unchanged
    }

    @Test
    @DisplayName("deleteDocument should remove entity from database")
    void testDeleteDocument_removesEntity() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("delete.txt", "delete.txt", "text/plain", "content".getBytes());
        DocumentCore created = documentCoreService.createDocument("To Delete", null, file);
        UUID documentId = created.getId();

        assertThat(documentCoreRepository.findById(documentId)).isPresent();

        // When
        documentCoreService.deleteDocument(documentId);

        // Then
        assertThat(documentCoreRepository.findById(documentId)).isEmpty();
    }

    @Test
    @Disabled("Temporarily disabled: GHS entity additions increased SessionFactory heap usage, pushing 10MB Hibernate deep-copy over OOM threshold")
    @DisplayName("createDocument should handle large files (10MB)")
    void testCreateDocument_handlesLargeFiles() throws IOException {
        // Given
        int largeFileSize = 10 * 1024 * 1024; // 10 MB
        byte[] largeContent = new byte[largeFileSize];
        for (int i = 0; i < largeFileSize; i++) {
            largeContent[i] = (byte) (i % 256);
        }
        MultipartFile largeFile =
                new MockMultipartFile("large.bin", "large.bin", "application/octet-stream", largeContent);

        // When
        DocumentCore created = documentCoreService.createDocument("Large File", null, largeFile);

        // Then
        assertThat(created.getFileSize()).isEqualTo(largeFileSize);

        // Verify retrieval
        DocumentCore retrieved = documentCoreRepository.findById(created.getId()).orElseThrow();
        assertThat(retrieved.getFileContent()).hasSize(largeFileSize);
        assertThat(retrieved.getFileContent()).isEqualTo(largeContent);
    }

    @Test
    @DisplayName("createDocument should throw IOException when file is empty")
    void testCreateDocument_throwsIOException_whenEmptyFile() {
        // Given
        MultipartFile emptyFile = new MockMultipartFile("empty.txt", "empty.txt", "text/plain", new byte[0]);

        // When/Then
        assertThatThrownBy(() -> documentCoreService.createDocument("Empty File", null, emptyFile))
                .isInstanceOf(IOException.class);
    }

    @Test
    @DisplayName("loadFileContentAsResource should preserve file integrity through round-trip")
    void testLoadFileContentAsResource_preservesFileIntegrity() throws IOException {
        // Given
        byte[] originalContent = new byte[1024];
        for (int i = 0; i < originalContent.length; i++) {
            originalContent[i] = (byte) (i % 256);
        }
        MultipartFile file =
                new MockMultipartFile("integrity.bin", "integrity.bin", "application/octet-stream", originalContent);

        // When
        DocumentCore created = documentCoreService.createDocument("Integrity Test", null, file);
        Resource resource = documentCoreService.loadFileContentAsResource(created.getId());
        byte[] retrievedContent = resource.getInputStream().readAllBytes();

        // Then
        assertThat(retrievedContent).isEqualTo(originalContent);
        assertThat(retrievedContent).hasSameSizeAs(originalContent);
    }
}
