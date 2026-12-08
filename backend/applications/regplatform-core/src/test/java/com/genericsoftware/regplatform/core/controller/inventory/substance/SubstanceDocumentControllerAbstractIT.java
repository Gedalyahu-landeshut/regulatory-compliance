package com.genericsoftware.regplatform.core.controller.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceDocumentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Abstract base class for SubstanceDocumentController integration tests.
 *
 * <p>
 * Tests end-to-end substance document management via REST API with real Keycloak authentication. Uses MockMvc for HTTP
 * testing with multipart file uploads. Note: NOT @Transactional because MockMvc makes real HTTP requests that don't
 * participate in test transactions.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("SubstanceDocumentController Integration Tests")
abstract class SubstanceDocumentControllerAbstractIT {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected KeycloakAuthHelper authHelper;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected SubstanceDocumentRepository substanceDocumentRepository;

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected InciRepository inciRepository;

    protected UUID substanceId;
    protected HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        authHeaders = authHelper.sysadminHeaders();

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
    @DisplayName("POST /documents should upload file and return 201 Created")
    void testUploadDocument_returnsCreated() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "substance-doc.pdf", "application/pdf",
                "Substance document content".getBytes());

        // When/Then
        mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId).file(file)
                .param("documentName", "Test Substance Document").param("comment", "Test comment").headers(authHeaders)
                .with(csrf())).andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.fileName").value("substance-doc.pdf"))
                .andExpect(jsonPath("$.mimeType").value("application/pdf"))
                .andExpect(jsonPath("$.substanceId").value(substanceId.toString()));
    }

    @Test
    @DisplayName("GET /documents/{id}/download should return file content")
    void testDownloadDocument_returnsFileContent() throws Exception {
        // Given - Upload a file first
        byte[] fileContent = "Substance document download test".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "download.txt", "text/plain", fileContent);

        MvcResult uploadResult = mockMvc
                .perform(multipart("/v1/substances/{substanceId}/documents", substanceId).file(file)
                        .param("documentName", "Download Test").headers(authHeaders).with(csrf()))
                .andExpect(status().isCreated()).andReturn();

        String documentId = objectMapper.readTree(uploadResult.getResponse().getContentAsString()).get("id").asText();

        // When/Then - Download the file
        MvcResult downloadResult = mockMvc
                .perform(get("/v1/substances/{substanceId}/documents/{documentId}/download", substanceId, documentId)
                        .headers(authHeaders))
                .andExpect(status().isOk()).andReturn();

        byte[] downloadedContent = downloadResult.getResponse().getContentAsByteArray();
        assertThat(downloadedContent).isEqualTo(fileContent);
    }

    @Test
    @DisplayName("GET /documents/{id} should return document metadata")
    void testGetDocument_returnsMetadata() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "metadata.txt", "text/plain", "content".getBytes());

        MvcResult uploadResult = mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId)
                .file(file).param("documentName", "Metadata Test").param("comment", "Test comment").headers(authHeaders)
                .with(csrf())).andReturn();

        String documentId = objectMapper.readTree(uploadResult.getResponse().getContentAsString()).get("id").asText();

        // When/Then
        mockMvc.perform(get("/v1/substances/{substanceId}/documents/{documentId}", substanceId, documentId)
                .headers(authHeaders)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(documentId))
                .andExpect(jsonPath("$.documentName").value("Metadata Test"))
                .andExpect(jsonPath("$.comment").value("Test comment"));
    }

    @Test
    @DisplayName("GET /documents should return paginated list")
    void testGetDocuments_returnsPaginatedList() throws Exception {
        // Given - Upload 3 documents
        for (int i = 1; i <= 3; i++) {
            MockMultipartFile file =
                    new MockMultipartFile("file", "file" + i + ".txt", "text/plain", ("content" + i).getBytes());
            mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId).file(file)
                    .param("documentName", "Doc " + i).headers(authHeaders).with(csrf()))
                    .andExpect(status().isCreated());
        }

        // When/Then
        mockMvc.perform(get("/v1/substances/{substanceId}/documents", substanceId).param("page", "0").param("size", "2")
                .headers(authHeaders)).andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.size").value(2)).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    @DisplayName("PUT /documents/{id} should update metadata")
    void testUpdateDocument_updatesMetadata() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "update.txt", "text/plain", "content".getBytes());

        MvcResult uploadResult = mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId)
                .file(file).param("documentName", "Original Name").param("comment", "Original Comment")
                .headers(authHeaders).with(csrf())).andReturn();

        String documentId = objectMapper.readTree(uploadResult.getResponse().getContentAsString()).get("id").asText();

        String updateJson = """
                {
                    "documentName": "Updated Name",
                    "comment": "Updated Comment"
                }
                """;

        // When/Then
        mockMvc.perform(put("/v1/substances/{substanceId}/documents/{documentId}", substanceId, documentId)
                .contentType(MediaType.APPLICATION_JSON).content(updateJson).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(jsonPath("$.documentName").value("Updated Name"))
                .andExpect(jsonPath("$.comment").value("Updated Comment"));
    }

    @Test
    @DisplayName("DELETE /documents/{id} should return 204 No Content")
    void testDeleteDocument_returnsNoContent() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "delete.txt", "text/plain", "content".getBytes());

        MvcResult uploadResult = mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId)
                .file(file).param("documentName", "Delete Test").headers(authHeaders).with(csrf())).andReturn();

        String documentId = objectMapper.readTree(uploadResult.getResponse().getContentAsString()).get("id").asText();

        // When/Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/documents/{documentId}", substanceId, documentId)
                .headers(authHeaders)).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /documents should validate required fields and return 400")
    void testUploadDocument_validatesRequiredFields() throws Exception {
        // Given - Missing documentName
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());

        // When/Then
        mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId).file(file).headers(authHeaders)
                .with(csrf())).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /documents/{id} should return 404 when document not found")
    void testGetDocument_returns404_whenNotFound() throws Exception {
        // Given
        UUID nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        // When/Then
        mockMvc.perform(get("/v1/substances/{substanceId}/documents/{documentId}", substanceId, nonExistentId)
                .headers(authHeaders)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /documents should handle multiple files for same substance")
    void testUploadDocument_handlesMultipleFiles() throws Exception {
        // Given/When - Upload 3 files
        for (int i = 1; i <= 3; i++) {
            MockMultipartFile file =
                    new MockMultipartFile("file", "doc" + i + ".txt", "text/plain", ("content" + i).getBytes());
            mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId).file(file)
                    .param("documentName", "Document " + i).headers(authHeaders).with(csrf()))
                    .andExpect(status().isCreated());
        }

        // Then - Verify all exist
        mockMvc.perform(get("/v1/substances/{substanceId}/documents", substanceId).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(3));
    }

    @Test
    @DisplayName("Round-trip upload/download should preserve file integrity")
    void testDownloadDocument_preservesFileIntegrity() throws Exception {
        // Given
        byte[] originalContent = new byte[1024];
        for (int i = 0; i < originalContent.length; i++) {
            originalContent[i] = (byte) (i % 256);
        }
        MockMultipartFile file =
                new MockMultipartFile("file", "integrity.bin", "application/octet-stream", originalContent);

        MvcResult uploadResult = mockMvc.perform(multipart("/v1/substances/{substanceId}/documents", substanceId)
                .file(file).param("documentName", "Integrity Test").headers(authHeaders).with(csrf())).andReturn();

        String documentId = objectMapper.readTree(uploadResult.getResponse().getContentAsString()).get("id").asText();

        // When
        MvcResult downloadResult = mockMvc
                .perform(get("/v1/substances/{substanceId}/documents/{documentId}/download", substanceId, documentId)
                        .headers(authHeaders))
                .andReturn();

        byte[] downloadedContent = downloadResult.getResponse().getContentAsByteArray();

        // Then
        assertThat(downloadedContent).isEqualTo(originalContent);
        assertThat(downloadedContent).hasSameSizeAs(originalContent);
    }
}
