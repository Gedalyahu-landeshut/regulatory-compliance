package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.RegulatoryNote;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.CreateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.dto.inventory.UpdateRegulatoryNoteRequest;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.RegulatoryNoteRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for RegulatoryNoteController with real database.
 *
 * <p>
 * Tests CRUD operations with actual database operations, not mocked services.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("RegulatoryNoteController Integration Tests")
class RegulatoryNoteControllerIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private KeycloakAuthHelper authHelper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private SubstanceRepository substanceRepository;
    @Autowired
    private InciRepository inciRepository;
    @Autowired
    private RegulatoryNoteRepository noteRepository;

    private Substance testSubstance;

    @BeforeEach
    @Transactional
    void setUp() {
        noteRepository.deleteAll();
        substanceRepository.deleteAll();
        inciRepository.deleteAll();

        Inci euInci = inciRepository.save(Inci.builder().name("Test EU Name").build());
        Inci usInci = inciRepository.save(Inci.builder().name("Test US Name").build());

        testSubstance = substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).build());
    }

    @Test
    @DisplayName("Create note returns 201 when authenticated as sysadmin and substance exists")
    void createNote_returns201_when_authenticatedAndSubstanceExists() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        String content = "Test regulatory note content";
        CreateRegulatoryNoteRequest request = new CreateRegulatoryNoteRequest(content);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/notes", testSubstance.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.substanceId").value(testSubstance.getId().toString()))
                .andExpect(jsonPath("$.content").value(content));
    }

    @Test
    @DisplayName("Create note returns 401 when not authenticated")
    void createNote_returns401_when_notAuthenticated() throws Exception {
        // Given
        String content = "Test regulatory note content";
        CreateRegulatoryNoteRequest request = new CreateRegulatoryNoteRequest(content);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/notes", testSubstance.getId())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create note returns 404 when substance not found")
    void createNote_returns404_when_substanceNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String content = "Test regulatory note content";
        CreateRegulatoryNoteRequest request = new CreateRegulatoryNoteRequest(content);
        String nonExistentSubstanceId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/notes", nonExistentSubstanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Get notes returns 200 with page of notes when authenticated")
    void getNotes_returns200_withPageOfNotes_when_authenticated() throws Exception {
        // Given
        noteRepository.save(RegulatoryNote.builder().substance(testSubstance).content("Note 1").build());
        noteRepository.save(RegulatoryNote.builder().substance(testSubstance).content("Note 2").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/notes", testSubstance.getId()).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Get notes returns 401 when not authenticated")
    void getNotes_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/notes", testSubstance.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Get notes returns 404 when substance not found")
    void getNotes_returns404_when_substanceNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentSubstanceId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/notes", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Get note by ID returns 200 when note exists and authenticated")
    void getNote_returns200_when_noteExistsAndAuthenticated() throws Exception {
        // Given
        RegulatoryNote note =
                noteRepository.save(RegulatoryNote.builder().substance(testSubstance).content("Test note").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(), note.getId())
                .headers(headers)).andExpect(status().isOk()).andExpect(jsonPath("$.content").value("Test note"))
                .andExpect(jsonPath("$.substanceId").value(testSubstance.getId().toString()));
    }

    @Test
    @DisplayName("Get note by ID returns 401 when not authenticated")
    void getNote_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(),
                "00000000-0000-0000-0000-000000000000")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Get note by ID returns 404 when note not found")
    void getNote_returns404_when_noteNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentNoteId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(), nonExistentNoteId)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Update note returns 200 when note exists and authenticated")
    void updateNote_returns200_when_noteExistsAndAuthenticated() throws Exception {
        // Given
        RegulatoryNote note = noteRepository
                .save(RegulatoryNote.builder().substance(testSubstance).content("Original content").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        String newContent = "Updated content";
        UpdateRegulatoryNoteRequest request = new UpdateRegulatoryNoteRequest(newContent);

        // When & Then
        mockMvc.perform(
                put("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(), note.getId()).headers(headers)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").value(newContent));
    }

    @Test
    @DisplayName("Update note returns 401 when not authenticated")
    void updateNote_returns401_when_notAuthenticated() throws Exception {
        // Given
        UpdateRegulatoryNoteRequest request = new UpdateRegulatoryNoteRequest("Updated content");

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(),
                "00000000-0000-0000-0000-000000000000").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Update note returns 404 when note not found")
    void updateNote_returns404_when_noteNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentNoteId = "00000000-0000-0000-0000-000000000000";
        UpdateRegulatoryNoteRequest request = new UpdateRegulatoryNoteRequest("Updated content");

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(), nonExistentNoteId)
                .headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("Delete note returns 204 when note exists and authenticated")
    void deleteNote_returns204_when_noteExistsAndAuthenticated() throws Exception {
        // Given
        RegulatoryNote note = noteRepository
                .save(RegulatoryNote.builder().substance(testSubstance).content("Note to delete").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(), note.getId())
                .headers(headers)).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Delete note returns 401 when not authenticated")
    void deleteNote_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(),
                "00000000-0000-0000-0000-000000000000")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Delete note returns 404 when note not found")
    void deleteNote_returns404_when_noteNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentNoteId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/notes/{noteId}", testSubstance.getId(), nonExistentNoteId)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}
