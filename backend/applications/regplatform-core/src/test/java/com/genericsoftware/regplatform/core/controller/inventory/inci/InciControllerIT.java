package com.genericsoftware.regplatform.core.controller.inventory;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.inci.CreateInciRequest;
import com.genericsoftware.regplatform.core.dto.inventory.inci.UpdateInciRequest;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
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

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@KeycloakBatchH2IntegrationTest
@DisplayName("InciController Integration Tests")
class InciControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InciRepository inciRepository;

    @Autowired
    private SubstanceRepository substanceRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        // Delete Substances first (they reference INCI)
        substanceRepository.deleteAll();
        inciRepository.deleteAll();
    }

    @Test
    @DisplayName("Create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInciRequest("TEST_INCI", "Ref", "Mono", "EU", "US", "Comment");

        // When & Then
        mockMvc.perform(post("/v1/incis").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("TEST_INCI"));
    }

    @Test
    @DisplayName("Create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateInciRequest("TEST_INCI", "Ref", "Mono", "EU", "US", "Comment");

        // When & Then
        mockMvc.perform(post("/v1/incis").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create returns 409 when INCI already exists")
    void create_returns409_when_inciAlreadyExists() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("EXISTING_INCI").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInciRequest("EXISTING_INCI", "Ref", "Mono", "EU", "US", "Comment");

        // When & Then
        mockMvc.perform(post("/v1/incis").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.detail").value("INCI with name 'EXISTING_INCI' already exists"));
    }

    @Test
    @DisplayName("Create returns 400 when request is invalid")
    void create_returns400_when_requestIsInvalid() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInciRequest("", "Ref", "Mono", "EU", "US", "Comment"); // Blank name

        // When & Then
        mockMvc.perform(post("/v1/incis").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    @DisplayName("findById returns 200 when INCI exists and authenticated")
    void findById_returns200_when_inciExistsAndAuthenticated() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("FIND_ME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}", saved.getId()).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("FIND_ME"));
    }

    @Test
    @DisplayName("findById returns 404 when INCI not found")
    void findById_returns404_when_inciNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}", nonExistentId).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("INCI with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("findById returns 401 when not authenticated")
    void findById_returns401_when_notAuthenticated() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("FIND_ME").build());

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}", saved.getId())).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("findAll returns 200 and paged results")
    void findAll_returns200_and_pagedResults() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("INCI_A").build());
        inciRepository.save(Inci.builder().name("INCI_B").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis?page=0&size=1").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2)).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("INCI_A"));
    }

    @Test
    @DisplayName("search returns 200 and filtered results")
    void search_returns200_and_filteredResults() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("SEARCH_ME").build());
        inciRepository.save(Inci.builder().name("ANOTHER").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=SEARCH").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("SEARCH_ME"));
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("OLD_NAME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateInciRequest(Optional.of("NEW_NAME"), Optional.of("Ref"), Optional.of("Mono"),
                Optional.of("EU"), Optional.of("US"), Optional.of("Comment"));

        // When & Then
        mockMvc.perform(put("/v1/incis/{id}", saved.getId()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("NEW_NAME"));
    }

    @Test
    @DisplayName("delete returns 204 when authenticated as sysadmin")
    void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("TO_DELETE").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/incis/{id}", saved.getId()).headers(headers)).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("checkUsage returns 200 with used=false when INCI not used")
    void checkUsage_returns200WithUsedFalse_when_inciNotUsed() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("UNUSED_INCI").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}/usage", saved.getId()).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.used").value(false));
    }

    @Test
    @DisplayName("checkUsage returns 200 with used=true when INCI used in Substance")
    void checkUsage_returns200WithUsedTrue_when_inciUsedInSubstance() throws Exception {
        // Given
        Inci euInci = inciRepository.save(Inci.builder().name("EU_INCI").build());
        Inci usInci = inciRepository.save(Inci.builder().name("US_INCI").build());
        substanceRepository.save(Substance.builder().euName(euInci).usName(usInci).allergens26(false).build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}/usage", euInci.getId()).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.used").value(true));
    }

    @Test
    @DisplayName("checkUsage returns 404 when INCI not found")
    void checkUsage_returns404_when_inciNotFound() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}/usage", "00000000-0000-0000-0000-000000000000").headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("checkUsage returns 401 when not authenticated")
    void checkUsage_returns401_when_notAuthenticated() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("TEST_INCI").build());

        // When & Then
        mockMvc.perform(get("/v1/incis/{id}/usage", saved.getId())).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("delete returns 403 when not authenticated as sysadmin")
    void delete_returns403_when_notSysadmin() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("DELETE_TEST").build());
        HttpHeaders headers = authHelper.regaffairsHeaders(); // Not sysadmin

        // When & Then
        mockMvc.perform(delete("/v1/incis/{id}", saved.getId()).headers(headers)).andExpect(status().isForbidden());
    }

    // ============ Filter Endpoint Tests ============

    @Test
    @DisplayName("filterByUsInventorySource returns 200 with matching results")
    void filterByUsInventorySource_returns200_when_sourceMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("FDA_APPROVED_1").usInventorySource("FDA Approved List").build());
        inciRepository.save(Inci.builder().name("FDA_APPROVED_2").usInventorySource("FDA-Registered").build());
        inciRepository.save(Inci.builder().name("OTHER").usInventorySource("Supplier List").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?usInventorySource=FDA").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    @DisplayName("filterByUsInventorySource returns 200 with case-insensitive matching")
    void filterByUsInventorySource_returnsCaseInsensitive_when_differentCases() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("TEST_1").usInventorySource("FDA Approved").build());
        inciRepository.save(Inci.builder().name("TEST_2").usInventorySource("fda list").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?usInventorySource=fda").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("filterByUsInventorySource returns 200 with empty page when no matches")
    void filterByUsInventorySource_returns200WithEmptyPage_when_noMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("TEST").usInventorySource("FDA List").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?usInventorySource=NonExistent").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(0))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    @DisplayName("filterByUsInventorySource supports pagination")
    void filterByUsInventorySource_supportsPagination_when_pagingParametersProvided() throws Exception {
        // Given
        for (int i = 0; i < 25; i++) {
            inciRepository.save(Inci.builder().name("FDA_" + i).usInventorySource("FDA Approved").build());
        }
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?usInventorySource=FDA&page=0&size=10").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(25))
                .andExpect(jsonPath("$.content.length()").value(10));

        mockMvc.perform(get("/v1/incis/search?usInventorySource=FDA&page=1&size=10").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(10));
    }

    @Test
    @DisplayName("filterByUsInventorySource returns 401 when not authenticated")
    void filterByUsInventorySource_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/incis/search?usInventorySource=FDA")).andExpect(status().isUnauthorized());
    }

    // ============ Search By Name Endpoint Tests ============

    @Test
    @DisplayName("searchByName returns 200 with matching results")
    void searchByName_returns200_when_nameMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("AQUA").build());
        inciRepository.save(Inci.builder().name("AQUA MARINE").build());
        inciRepository.save(Inci.builder().name("GLYCERIN").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search/by-name?name=AQUA").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2)).andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("AQUA"))
                .andExpect(jsonPath("$.content[1].name").value("AQUA MARINE"));
    }

    @Test
    @DisplayName("searchByName returns 200 with case-insensitive matching")
    void searchByName_returnsCaseInsensitive_when_differentCases() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("Water").build());
        inciRepository.save(Inci.builder().name("WATER EXTRACT").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search/by-name?name=water").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("searchByName returns 200 with empty page when no matches")
    void searchByName_returns200WithEmptyPage_when_noMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("GLYCERIN").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search/by-name?name=NonExistent").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(0))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    @DisplayName("searchByName supports pagination")
    void searchByName_supportsPagination_when_pagingParametersProvided() throws Exception {
        // Given
        for (int i = 0; i < 25; i++) {
            inciRepository.save(Inci.builder().name("INGREDIENT_" + i).build());
        }
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search/by-name?name=INGREDIENT&page=0&size=10").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(25))
                .andExpect(jsonPath("$.content.length()").value(10));

        mockMvc.perform(get("/v1/incis/search/by-name?name=INGREDIENT&page=1&size=10").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(10));
    }

    @Test
    @DisplayName("searchByName returns 401 when not authenticated")
    void searchByName_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/incis/search/by-name?name=TEST")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("searchByName returns 400 when name parameter is missing")
    void searchByName_returns400_when_nameParameterMissing() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search/by-name").headers(headers)).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("filterByEuInventorySource returns 200 with matching results")
    void filterByEuInventorySource_returns200_when_sourceMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("ECHA_1").euInventorySource("ECHA Registered").build());
        inciRepository.save(Inci.builder().name("ECHA_2").euInventorySource("ECHA Listed").build());
        inciRepository.save(Inci.builder().name("OTHER").euInventorySource("EU Approved").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?euInventorySource=ECHA").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    @DisplayName("filterByEuInventorySource returns 200 with case-insensitive matching")
    void filterByEuInventorySource_returnsCaseInsensitive_when_differentCases() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("EU_1").euInventorySource("ECHA Registered").build());
        inciRepository.save(Inci.builder().name("EU_2").euInventorySource("echa list").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?euInventorySource=echa").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("filterByEuInventorySource returns 200 with empty page when no matches")
    void filterByEuInventorySource_returns200WithEmptyPage_when_noMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("TEST").euInventorySource("ECHA Registered").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?euInventorySource=NonExistent").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    @DisplayName("filterByEuInventorySource supports pagination")
    void filterByEuInventorySource_supportsPagination_when_pagingParametersProvided() throws Exception {
        // Given
        for (int i = 0; i < 15; i++) {
            inciRepository.save(Inci.builder().name("ECHA_" + i).euInventorySource("ECHA Registered").build());
        }
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?euInventorySource=ECHA&page=0&size=5").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(15))
                .andExpect(jsonPath("$.content.length()").value(5));
    }

    @Test
    @DisplayName("filterByEuInventorySource returns 401 when not authenticated")
    void filterByEuInventorySource_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/incis/search?euInventorySource=ECHA")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("globalSearch returns 200 with matching results from name field")
    void globalSearch_returns200_when_queryMatchesNameField() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("Water").usInventorySource("FDA").build());
        inciRepository.save(Inci.builder().name("Glycerin").comment("Water-based").build());
        inciRepository.save(Inci.builder().name("Alcohol").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=water&textOperator=CONTAINS").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("globalSearch returns 200 with matching results from all fields")
    void globalSearch_returns200_when_queryMatchesMultipleFields() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("Ingredient1").annexReference("FDA-2024-001").build());
        inciRepository.save(Inci.builder().name("Ingredient2").usMonograph("FDA-Approved").build());
        inciRepository.save(Inci.builder().name("Ingredient3").usInventorySource("FDA List").build());
        inciRepository.save(Inci.builder().name("Ingredient4").euInventorySource("FDA Related").build());
        inciRepository.save(Inci.builder().name("Ingredient5").comment("Contains FDA reference").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=FDA&textOperator=CONTAINS").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(5));
    }

    @Test
    @DisplayName("globalSearch returns 200 with case-insensitive matching")
    void globalSearch_returnsCaseInsensitive_when_differentCases() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("GLYCERIN").build());
        inciRepository.save(Inci.builder().name("Ingredient").comment("glycerin based").build());
        inciRepository.save(Inci.builder().name("Alcohol").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=GLYCERIN").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("globalSearch returns 200 with empty page when no matches")
    void globalSearch_returns200WithEmptyPage_when_noMatches() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("TEST").build());
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=NonExistentQuery").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    @DisplayName("globalSearch supports pagination and sorting")
    void globalSearch_supportsPaginationAndSorting_when_parametersProvided() throws Exception {
        // Given
        for (int i = 0; i < 30; i++) {
            inciRepository.save(Inci.builder().name("Ingredient_" + i).comment("Contains water").build());
        }
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=water&textOperator=CONTAINS&page=0&size=10").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page.totalElements").value(30))
                .andExpect(jsonPath("$.content.length()").value(10));

        mockMvc.perform(get("/v1/incis/search?text=water&textOperator=CONTAINS&page=1&size=10").headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(10));
    }

    @Test
    @DisplayName("globalSearch returns 401 when not authenticated")
    void globalSearch_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=water")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("globalSearch works with regulatory affairs specialist role")
    void globalSearch_returns200_when_authenticatedAsRegaffairs() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("Water").comment("Primary solvent").build());
        HttpHeaders headers = authHelper.regaffairsHeaders();

        // When & Then
        mockMvc.perform(get("/v1/incis/search?text=Water").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    @DisplayName("create returns uppercase name when provided in lowercase")
    void create_returnsUppercaseName_when_providedInLowercase() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInciRequest("lowercase_inci", "Ref", "Mono", "EU", "US", "Comment");

        // When & Then
        mockMvc.perform(post("/v1/incis").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("LOWERCASE_INCI"));
    }

    @Test
    @DisplayName("create returns uppercase name when provided in mixed case")
    void create_returnsUppercaseName_when_providedInMixedCase() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInciRequest("MixedCase_Inci", "Ref", "Mono", "EU", "US", "Comment");

        // When & Then
        mockMvc.perform(post("/v1/incis").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("MIXEDCASE_INCI"));
    }

    @Test
    @DisplayName("update returns uppercase name when provided in lowercase")
    void update_returnsUppercaseName_when_providedInLowercase() throws Exception {
        // Given
        Inci saved = inciRepository.save(Inci.builder().name("OLD_NAME").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateInciRequest(Optional.of("lowercase_newname"), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/incis/{id}", saved.getId()).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("LOWERCASE_NEWNAME"));
    }

    @Test
    @DisplayName("create returns 409 when lowercase name matches existing uppercase name")
    void create_returns409_when_lowercaseNameMatchesExistingUppercase() throws Exception {
        // Given
        inciRepository.save(Inci.builder().name("AQUA").build());
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateInciRequest("aqua", "Ref", "Mono", "EU", "US", "Comment");

        // When & Then
        mockMvc.perform(post("/v1/incis").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource"));
    }
}
