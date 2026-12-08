package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAlias;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceAliasesRequest;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAliasTypeRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for SubstanceAliasController.
 *
 * <p>
 * Tests CRUD operations for substance aliases with authentication and error scenarios.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("SubstanceAliasController Integration Tests")
class SubstanceAliasControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubstanceRepository substanceRepository;

    @Autowired
    private SubstanceAliasTypeRepository aliasTypeRepository;

    @Autowired
    private InciRepository inciRepository;

    @Autowired
    private SubstanceAliasRepository substanceAliasRepository;

    private UUID substanceId;
    private UUID aliasTypeId;
    private UUID inciId;
    private Substance substance;
    private SubstanceAliasType aliasType;
    private Inci inci;

    @BeforeEach
    @Transactional
    void setUp() {
        substanceAliasRepository.deleteAll();
        substanceRepository.deleteAll();
        aliasTypeRepository.deleteAll();
        inciRepository.deleteAll();

        // Create test INCIs for substance
        Inci euInci = Inci.builder().name("EU-INCI-TEST").build();
        euInci = inciRepository.save(euInci);

        Inci usInci = Inci.builder().name("US-INCI-TEST").build();
        usInci = inciRepository.save(usInci);

        // Create test substance
        substance = Substance.builder().euName(euInci).usName(usInci).build();
        substance = substanceRepository.save(substance);
        substanceId = substance.getId();

        // Create test alias type
        aliasType = SubstanceAliasType.builder().name("Trade Name").build();
        aliasType = aliasTypeRepository.save(aliasType);
        aliasTypeId = aliasType.getId();

        // Create test INCI for alias
        inci = Inci.builder().name("GLYCERIN").build();
        inci = inciRepository.save(inci);
        inciId = inci.getId();
    }

    @Test
    @DisplayName("POST adds alias and returns 201 when authenticated as sysadmin")
    void addAlias_returns201_whenAuthenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "substanceId": "%s",
                    "aliasTypeId": "%s",
                    "inciId": "%s"
                }
                """.formatted(substanceId, aliasTypeId, inciId);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.substanceId").value(substanceId.toString()))
                .andExpect(jsonPath("$.aliasTypeId").value(aliasTypeId.toString()))
                .andExpect(jsonPath("$.aliasTypeName").value("Trade Name"))
                .andExpect(jsonPath("$.inci.id").value(inciId.toString()))
                .andExpect(jsonPath("$.inci.name").value("GLYCERIN"));
    }

    @Test
    @DisplayName("POST returns 401 when not authenticated")
    void addAlias_returns401_whenNotAuthenticated() throws Exception {
        // Given
        String requestBody = """
                {
                    "substanceId": "%s",
                    "aliasTypeId": "%s",
                    "inciId": "%s"
                }
                """.formatted(substanceId, aliasTypeId, inciId);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/aliases", substanceId)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST returns 404 when substance not found")
    void addAlias_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "substanceId": "%s",
                    "aliasTypeId": "%s",
                    "inciId": "%s"
                }
                """.formatted(nonExistentSubstanceId, aliasTypeId, inciId);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/aliases", nonExistentSubstanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("POST returns 404 when alias type not found")
    void addAlias_returns404_whenAliasTypeNotFound() throws Exception {
        // Given
        UUID nonExistentAliasTypeId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "substanceId": "%s",
                    "aliasTypeId": "%s",
                    "inciId": "%s"
                }
                """.formatted(substanceId, nonExistentAliasTypeId, inciId);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("POST returns 404 when INCI not found")
    void addAlias_returns404_whenInciNotFound() throws Exception {
        // Given
        UUID nonExistentInciId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "substanceId": "%s",
                    "aliasTypeId": "%s",
                    "inciId": "%s"
                }
                """.formatted(substanceId, aliasTypeId, nonExistentInciId);

        // When & Then
        mockMvc.perform(post("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("POST returns 409 when alias already exists")
    void addAlias_returns409_whenAliasAlreadyExists() throws Exception {
        // Given - First create an alias
        substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build());

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String requestBody = """
                {
                    "substanceId": "%s",
                    "aliasTypeId": "%s",
                    "inciId": "%s"
                }
                """.formatted(substanceId, aliasTypeId, inciId);

        // When & Then - Try to create duplicate
        mockMvc.perform(post("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource"));
    }

    @Test
    @DisplayName("GET returns 200 with paginated alias types and values when aliases exist")
    void getAliases_returns200_withAliasTypesAndValues_whenAliasesExist() throws Exception {
        // Given - Create one alias for this substance
        SubstanceAlias alias1 = substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build());

        // Create another alias type with a different INCI
        Inci inci2 = Inci.builder().name("PROPYLENE GLYCOL").build();
        inci2 = inciRepository.save(inci2);

        SubstanceAliasType aliasType2 = SubstanceAliasType.builder().name("ECHA Name").build();
        aliasType2 = aliasTypeRepository.save(aliasType2);

        SubstanceAlias alias2 = substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType2).inci(inci2).build());

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/aliases", substanceId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].aliasType.name").value("ECHA Name"))
                .andExpect(jsonPath("$.content[0].values").isArray())
                .andExpect(jsonPath("$.content[0].values.length()").value(1))
                .andExpect(jsonPath("$.content[0].values[0].inci.name").value("PROPYLENE GLYCOL"))
                .andExpect(jsonPath("$.content[1].aliasType.name").value("Trade Name"))
                .andExpect(jsonPath("$.content[1].values.length()").value(1))
                .andExpect(jsonPath("$.content[1].values[0].inci.name").value("GLYCERIN"));
    }

    @Test
    @DisplayName("GET returns 200 with alias types having empty values when no assignments")
    void getAliases_returns200_withEmptyValues_whenNoAssignments() throws Exception {
        // Given - Create another alias type with no assignments
        SubstanceAliasType aliasType2 = SubstanceAliasType.builder().name("ECHA Name").build();
        aliasType2 = aliasTypeRepository.save(aliasType2);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/aliases", substanceId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2)).andExpect(jsonPath("$.content[0].values").isArray())
                .andExpect(jsonPath("$.content[0].values.length()").value(0))
                .andExpect(jsonPath("$.content[1].values").isArray())
                .andExpect(jsonPath("$.content[1].values.length()").value(0));
    }

    @Test
    @DisplayName("GET returns 404 when substance not found")
    void getAliases_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/substances/{substanceId}/aliases", nonExistentSubstanceId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE removes alias and returns 204")
    void removeAlias_returns204_whenSuccessfullyDeleted() throws Exception {
        // Given
        SubstanceAlias saved = substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build());

        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(
                delete("/v1/substances/{substanceId}/aliases/{aliasId}", substanceId, saved.getId()).headers(headers))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE returns 404 when substance not found")
    void removeAlias_returns404_whenSubstanceNotFound() throws Exception {
        // Given
        UUID nonExistentSubstanceId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        UUID aliasId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/aliases/{aliasId}", nonExistentSubstanceId, aliasId)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE returns 404 when alias not found")
    void removeAlias_returns404_whenAliasNotFound() throws Exception {
        // Given
        UUID nonExistentAliasId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/aliases/{aliasId}", substanceId, nonExistentAliasId)
                .headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated")
    void removeAlias_returns401_whenNotAuthenticated() throws Exception {
        // Given
        SubstanceAlias saved = substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build());

        // When & Then
        mockMvc.perform(delete("/v1/substances/{substanceId}/aliases/{aliasId}", substanceId, saved.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT updates aliases and returns 200 with paginated response")
    void updateAliases_returns200_whenSuccessfullyUpdated() throws Exception {
        // Given - Create additional INCI and alias type
        Inci inci2 = Inci.builder().name("PROPYLENE GLYCOL").build();
        inci2 = inciRepository.save(inci2);

        SubstanceAliasType aliasType2 = SubstanceAliasType.builder().name("ECHA Name").build();
        aliasType2 = aliasTypeRepository.save(aliasType2);

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        UpdateSubstanceAliasesRequest request = new UpdateSubstanceAliasesRequest(
                List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, inci2.getId()),
                        new SubstanceAliasAssignmentRequest(aliasType2.getId(), null)));

        String requestBody = objectMapper.writeValueAsString(request);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[*].aliasType.name").value(containsInAnyOrder("Trade Name", "ECHA Name")))
                // ECHA Name (index 0, alphabetically) has no values
                .andExpect(jsonPath("$.content[0].values.length()").value(0))
                // Trade Name (index 1) has PROPYLENE GLYCOL value
                .andExpect(jsonPath("$.content[1].values[0].inci.name").value("PROPYLENE GLYCOL"));
    }

    @Test
    @DisplayName("PUT removes assignment when inciId is null")
    void updateAliases_removesAssignment_whenInciIdIsNull() throws Exception {
        // Given - Create an existing alias
        SubstanceAlias existing = substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build());

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        UpdateSubstanceAliasesRequest request =
                new UpdateSubstanceAliasesRequest(List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, null)));

        String requestBody = objectMapper.writeValueAsString(request);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].values").isArray())
                .andExpect(jsonPath("$.content[0].values.length()").value(0));
    }

    @Test
    @DisplayName("PUT returns 404 when alias type not found")
    void updateAliases_returns404_whenAliasTypeNotFound() throws Exception {
        // Given
        UUID nonExistentAliasTypeId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        UpdateSubstanceAliasesRequest request = new UpdateSubstanceAliasesRequest(
                List.of(new SubstanceAliasAssignmentRequest(nonExistentAliasTypeId, inci.getId())));

        String requestBody = objectMapper.writeValueAsString(request);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/aliases", substanceId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("PUT returns 401 when not authenticated")
    void updateAliases_returns401_whenNotAuthenticated() throws Exception {
        // Given
        UpdateSubstanceAliasesRequest request = new UpdateSubstanceAliasesRequest(
                List.of(new SubstanceAliasAssignmentRequest(aliasTypeId, inci.getId())));

        String requestBody = objectMapper.writeValueAsString(request);

        // When & Then
        mockMvc.perform(put("/v1/substances/{substanceId}/aliases", substanceId).contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)).andExpect(status().isUnauthorized());
    }
}
