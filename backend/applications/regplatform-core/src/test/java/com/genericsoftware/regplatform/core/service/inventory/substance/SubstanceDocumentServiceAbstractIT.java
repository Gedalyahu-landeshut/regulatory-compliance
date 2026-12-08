package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceDocumentResponse;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceDocumentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceDocumentService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Abstract base class for SubstanceDocumentService integration tests.
 *
 * <p>
 * Tests substance document operations with real database persistence. No mocking - uses real Spring beans and database.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("SubstanceDocumentService Integration Tests")
@Transactional
abstract class SubstanceDocumentServiceAbstractIT {

    @Autowired
    protected SubstanceDocumentService substanceDocumentService;

    @Autowired
    protected SubstanceDocumentRepository substanceDocumentRepository;

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected InciRepository inciRepository;

    protected UUID substanceId;

    @BeforeEach
    void setUp() {
        // Create INCI names (required for Substance)
        Inci euInci = inciRepository.save(Inci.builder().name("Water").build());

        Inci usInci = inciRepository.save(Inci.builder().name("Aqua").build());

        // Create test substance
        Substance substance =
                substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).allergens26(false).build());
        substanceId = substance.getId();
    }

    @AfterEach
    void tearDown() {
        substanceDocumentRepository.deleteAll();
        substanceRepository.deleteAll();
        inciRepository.deleteAll();
    }

    @Test
    @DisplayName("createDocument should persist substance document with all fields")
    void testCreateDocument_persistsSubstanceDocument() throws IOException {
        // Given
        String documentName = "Test Substance Document";
        String comment = "Test comment";
        byte[] fileContent = "Substance document content".getBytes();
        MultipartFile file = new MockMultipartFile("substance.pdf", "substance.pdf", "application/pdf", fileContent);

        // When
        SubstanceDocumentResponse response =
                substanceDocumentService.createDocument(substanceId, documentName, comment, file);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull();
        assertThat(response.substanceId()).isEqualTo(substanceId);
        assertThat(response.fileName()).isEqualTo("substance.pdf");
        assertThat(response.fileSize()).isEqualTo(fileContent.length);
        assertThat(response.mimeType()).isEqualTo("application/pdf");
        assertThat(response.comment()).isEqualTo(comment);
    }

    @Test
    @DisplayName("findById should return document by ID")
    void testFindById_returnsDocument() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());
        SubstanceDocumentResponse created =
                substanceDocumentService.createDocument(substanceId, "Find By ID Test", null, file);

        // When
        SubstanceDocumentResponse retrieved = substanceDocumentService.findById(substanceId, created.id());

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.id()).isEqualTo(created.id());
        assertThat(retrieved.fileName()).isEqualTo("test.txt");
        assertThat(retrieved.substanceId()).isEqualTo(substanceId);
    }

    @Test
    @DisplayName("findBySubstanceId should return paginated results")
    void testFindBySubstanceId_returnsPaginatedResults() throws IOException {
        // Given
        MultipartFile file1 = new MockMultipartFile("file1.txt", "file1.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("file2.txt", "file2.txt", "text/plain", "content2".getBytes());
        MultipartFile file3 = new MockMultipartFile("file3.txt", "file3.txt", "text/plain", "content3".getBytes());

        substanceDocumentService.createDocument(substanceId, "Doc 1", null, file1);
        substanceDocumentService.createDocument(substanceId, "Doc 2", null, file2);
        substanceDocumentService.createDocument(substanceId, "Doc 3", null, file3);

        Pageable pageable = PageRequest.of(0, 2);

        // When
        Page<SubstanceDocumentResponse> page = substanceDocumentService.findBySubstanceId(substanceId, pageable);

        // Then
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getSize()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("updateDocument should update name and comment")
    void testUpdateDocument_updatesNameAndComment() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("original.txt", "original.txt", "text/plain", "content".getBytes());
        SubstanceDocumentResponse created =
                substanceDocumentService.createDocument(substanceId, "Original Name", "Original Comment", file);

        // When
        SubstanceDocumentResponse updated =
                substanceDocumentService.updateDocument(substanceId, created.id(), "Updated Name", "Updated Comment");

        // Then
        assertThat(updated.documentName()).isEqualTo("Updated Name");
        assertThat(updated.comment()).isEqualTo("Updated Comment");
        assertThat(updated.fileSize()).isEqualTo("content".getBytes().length); // File content unchanged
    }

    @Test
    @DisplayName("deleteDocument should remove document and file")
    void testDeleteDocument_removesDocumentAndFile() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("delete.txt", "delete.txt", "text/plain", "content".getBytes());
        SubstanceDocumentResponse created =
                substanceDocumentService.createDocument(substanceId, "Delete Test", null, file);

        // When
        substanceDocumentService.deleteDocument(substanceId, created.id());

        // Then
        assertThat(substanceDocumentRepository.findById(created.id())).isEmpty();
    }

    @Test
    @DisplayName("createDocument should throw ResourceNotFoundException when substance missing")
    void testCreateDocument_throwsNotFound_whenSubstanceMissing() {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        MultipartFile file = new MockMultipartFile("test.txt", "test.txt", "text/plain", "content".getBytes());

        // When/Then
        assertThatThrownBy(() -> substanceDocumentService.createDocument(nonExistentSubstanceId, "Test", null, file))
                .hasMessageContaining("exception.substance.not.found.by.id");
    }

    @Test
    @DisplayName("downloadDocumentAsResource should return file content as Resource")
    void testLoadDocumentAsResource_returnsFileContent() throws IOException {
        // Given
        byte[] fileContent = "Download test content".getBytes();
        MultipartFile file = new MockMultipartFile("download.txt", "download.txt", "text/plain", fileContent);
        SubstanceDocumentResponse created =
                substanceDocumentService.createDocument(substanceId, "Download Test", null, file);

        // When
        Resource resource = substanceDocumentService.downloadDocumentAsResource(substanceId, created.id());

        // Then
        assertThat(resource).isNotNull();
        assertThat(resource.contentLength()).isEqualTo(fileContent.length);
        assertThat(resource.getInputStream().readAllBytes()).isEqualTo(fileContent);
    }

    @Test
    @DisplayName("createDocument should handle multiple documents for same substance")
    void testCreateDocument_handlesMultipleDocuments() throws IOException {
        // Given
        MultipartFile file1 = new MockMultipartFile("doc1.txt", "doc1.txt", "text/plain", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("doc2.txt", "doc2.txt", "text/plain", "content2".getBytes());
        MultipartFile file3 = new MockMultipartFile("doc3.txt", "doc3.txt", "text/plain", "content3".getBytes());

        // When
        SubstanceDocumentResponse doc1 =
                substanceDocumentService.createDocument(substanceId, "Doc 1", "Comment 1", file1);
        SubstanceDocumentResponse doc2 =
                substanceDocumentService.createDocument(substanceId, "Doc 2", "Comment 2", file2);
        SubstanceDocumentResponse doc3 =
                substanceDocumentService.createDocument(substanceId, "Doc 3", "Comment 3", file3);

        // Then
        assertThat(doc1.id()).isNotEqualTo(doc2.id()).isNotEqualTo(doc3.id());

        // Verify all documents exist
        Page<SubstanceDocumentResponse> allDocs =
                substanceDocumentService.findBySubstanceId(substanceId, PageRequest.of(0, 10));
        assertThat(allDocs.getTotalElements()).isEqualTo(3);
    }
}
