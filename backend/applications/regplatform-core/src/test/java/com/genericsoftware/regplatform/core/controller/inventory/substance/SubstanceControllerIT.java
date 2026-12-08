package com.genericsoftware.regplatform.core.controller.inventory;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchRequest;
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

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@KeycloakBatchH2IntegrationTest
@DisplayName("SubstanceController Integration Tests")
class SubstanceControllerIT {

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

    @BeforeEach
    @Transactional
    void setUp() {
        noteRepository.deleteAll();
        substanceRepository.deleteAll();
        inciRepository.deleteAll();
    }

    @Test
    @DisplayName("Create returns 201 when authenticated as sysadmin and INCIs exist")
    void create_returns201_when_authenticatedAndIncisExist() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("EU_INCI").build());
        inciRepository.save(Inci.builder().name("US_INCI").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        var request = new CreateSubstanceRequest("EU_INCI", "US_INCI", false, "Notes", Collections.emptyList());

        // When & Then
        mockMvc.perform(post("/v1/substances").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.euName").value("EU_INCI"));
    }

    @Test
    @DisplayName("Create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateSubstanceRequest("EU_INCI", "US_INCI", false, "Notes", Collections.emptyList());

        // When & Then
        mockMvc.perform(post("/v1/substances").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create returns 404 when INCI does not exist")
    void create_returns404_when_inciDoesNotExist() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request =
                new CreateSubstanceRequest("NON_EXISTENT_INCI", "US_INCI", false, "Notes", Collections.emptyList());

        // When & Then
        mockMvc.perform(post("/v1/substances").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("INCI with name 'NON_EXISTENT_INCI' not found for EU name"));
    }

    @Test
    @DisplayName("findById returns 200 when Substance exists and authenticated")
    void findById_returns200_when_substanceExistsAndAuthenticated() throws Exception {
        // Given
        Inci euInci = inciRepository.save(Inci.builder().name("EU_INCI").build());
        Inci usInci = inciRepository.save(Inci.builder().name("US_INCI").build());
        Substance saved = substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/substances/{id}", saved.getId()).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.euName").value("EU_INCI"));
    }

    @Test
    @DisplayName("findById returns 404 when substance not found")
    void findById_returns404_when_substanceNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/substances/{id}", nonExistentId).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Substance with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("findAll returns 200 and paged results")
    void findAll_returns200_and_pagedResults() throws Exception {
        // Given
        Inci euInci = inciRepository.save(Inci.builder().name("EU_INCI").build());
        Inci usInci = inciRepository.save(Inci.builder().name("US_INCI").build());
        Substance substance = Substance.builder().euName(euInci).usName(usInci).build();
        substanceRepository.save(substance);
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/substances?page=0&size=1").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    @DisplayName("search returns 200 and filtered results")
    void search_returns200_and_filteredResults() throws Exception {
        // Given
        Inci euInci = inciRepository.save(Inci.builder().name("SEARCH_ME_EU").build());
        Inci usInci = inciRepository.save(Inci.builder().name("SEARCH_ME_US").build());
        substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        var searchRequest = new SubstanceSearchRequest("SEARCH_ME", null, null, null, null, null);

        // When & Then
        mockMvc.perform(post("/v1/substances/search").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest))).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].euName").value("SEARCH_ME_EU"));
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        Inci oldEuInci = inciRepository.save(Inci.builder().name("OLD_EU_INCI").build());
        Inci oldUsInci = inciRepository.save(Inci.builder().name("OLD_US_INCI").build());
        Inci newEuInci = inciRepository.save(Inci.builder().name("NEW_EU_INCI").build());
        Substance saved = substanceRepository.save(Substance.builder().euName(oldEuInci).usName(oldUsInci).build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        var request = new CreateSubstanceRequest("NEW_EU_INCI", null, false, "Notes", Collections.emptyList());

        // When & Then
        mockMvc.perform(put("/v1/substances/{id}", saved.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.euName").value("NEW_EU_INCI"));
    }

    @Test
    @DisplayName("delete returns 204 when authenticated as sysadmin")
    void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
        // Given
        Inci euInci = inciRepository.save(Inci.builder().name("TO_DELETE").build());
        Inci usInci = inciRepository.save(Inci.builder().name("TO_DELETE_US").build());
        Substance saved = substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/substances/{id}", saved.getId()).headers(headers))
                .andExpect(status().isNoContent());
    }
}
