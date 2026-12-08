package com.genericsoftware.regplatform.core.controller.inventory.impurity;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRequest;
import com.genericsoftware.regplatform.core.repository.ImpurityCasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full integration tests for ImpurityController with real database and service layer.
 *
 * <p>
 * Tests verify end-to-end functionality including HTTP layer, service layer, and database persistence. No mocks are
 * used - all tests run against a real H2 database with real Keycloak authentication.
 *
 * @since 1.7
 */
@KeycloakBatchH2IntegrationTest
@Transactional
@DisplayName("ImpurityController Integration Tests")
class ImpurityControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ImpurityRepository impurityRepository;

    @Autowired
    private ImpurityCasNumberRepository impurityCasNumberRepository;

    @Autowired
    private CasNumberRepository casNumberRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    @Transactional
    void setUp() {
        // Delete junction records first to avoid foreign key constraint violations
        impurityCasNumberRepository.deleteAll();
        impurityRepository.deleteAll();
    }

    protected Impurity createImpurityWithCasNumbers(String name, String comment, String... casNumbers) {
        Impurity impurity = Impurity.builder().name(name).comment(comment).casNumbers(new ArrayList<>()).build();
        // Save impurity first to get ID
        impurity = impurityRepository.save(impurity);

        // Then create and save ImpurityCasNumber records (no cascade)
        for (String casValue : casNumbers) {
            CasNumber casNumber = casNumberRepository.findByValue(casValue)
                    .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value(casValue).build()));
            ImpurityCasNumber casNum = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
            impurityCasNumberRepository.save(casNum);
            impurity.getCasNumbers().add(casNum);
        }
        return impurity;
    }

    @Test
    @DisplayName("Create impurity returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("Lead", List.of("7439-92-1"), "Heavy metal impurity");

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("Lead"))
                .andExpect(jsonPath("$.casNumbers").isArray()).andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.comment").value("Heavy metal impurity"));

        // Verify database state
        List<Impurity> impurities = impurityRepository.findAll();
        assertThat(impurities).hasSize(1);
        assertThat(impurities.get(0).getName()).isEqualTo("Lead");
        assertThat(impurities.get(0).getCasNumbers()).hasSize(1);
        assertThat(impurities.get(0).getCasNumbers().get(0).getCasNumberValue()).isEqualTo("7439-92-1");
    }

    @Test
    @DisplayName("Create impurity with multiple CAS numbers returns 201")
    void create_returns201_when_multipleCasNumbers() throws Exception {
        // Given
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRequest("Lead Compound", List.of("7439-92-1", "7439-97-6", "301-04-2"),
                "Heavy metal compound");

        // When & Then
        mockMvc.perform(post("/v1/impurities").headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("Lead Compound"))
                .andExpect(jsonPath("$.casNumbers").isArray()).andExpect(jsonPath("$.casNumbers.length()").value(3))
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.casNumbers[1]").value("7439-97-6"))
                .andExpect(jsonPath("$.casNumbers[2]").value("301-04-2"));

        // Verify database state
        List<Impurity> impurities = impurityRepository.findAll();
        assertThat(impurities).hasSize(1);
        assertThat(impurities.get(0).getCasNumbers()).hasSize(3);
    }

    @Test
    @DisplayName("Create impurity returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        var request = new CreateImpurityRequest("Lead", List.of("7439-92-1"), "Heavy metal impurity");

        // When & Then
        mockMvc.perform(post("/v1/impurities").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());

        // Verify no data was created
        assertThat(impurityRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("FindById returns 200 when impurity exists and authenticated")
    void findById_returns200_when_impurityExistsAndAuthenticated() throws Exception {
        // Given - Create impurity in database
        Impurity impurity = impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/impurities/{id}", impurity.getId()).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(impurity.getId().toString()))
                .andExpect(jsonPath("$.name").value("Lead")).andExpect(jsonPath("$.casNumbers").isArray())
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"));
    }

    @Test
    @DisplayName("FindById returns 404 when impurity not found")
    void findById_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/impurities/{id}", id).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("FindAll returns 200 with page of impurities when authenticated")
    void findAll_returns200_withPageOfImpurities_when_authenticated() throws Exception {
        // Given - Create multiple impurities in database
        impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));
        impurityRepository.save(createImpurityWithCasNumbers("Mercury", "Heavy metal", "7439-97-6"));
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(get("/v1/impurities").headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Search returns 200 with matching impurities when authenticated")
    void search_returns200_withMatchingImpurities_when_authenticated() throws Exception {
        // Given - Create impurities in database
        impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));
        impurityRepository.save(createImpurityWithCasNumbers("Mercury", "Heavy metal", "7439-97-6"));
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then - Search by name
        mockMvc.perform(get("/v1/impurities/search").headers(headers).param("text", "lead")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Lead"));
    }

    @Test
    @DisplayName("Search by CAS number finds impurity with multiple CAS numbers")
    void search_returnsImpurity_when_searchingByCasNumber() throws Exception {
        // Given - Create impurity with 3 CAS numbers
        impurityRepository.save(
                createImpurityWithCasNumbers("Lead Compound", "Heavy metal", "7439-92-1", "7439-97-6", "301-04-2"));
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then - Search by second CAS number
        mockMvc.perform(get("/v1/impurities/search").headers(headers).param("text", "7439-97"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Lead Compound"))
                .andExpect(jsonPath("$.content[0].casNumbers.length()").value(3));
    }

    @Test
    @DisplayName("Update impurity returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given - Create impurity in database
        Impurity impurity = impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead (Updated)"), Optional.of(List.of("7439-92-1")),
                Optional.of("Updated comment"));

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", impurity.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Lead (Updated)"))
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.comment").value("Updated comment"));

        // Verify database state
        Impurity updated = impurityRepository.findById(impurity.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Lead (Updated)");
        assertThat(updated.getComment()).isEqualTo("Updated comment");
    }

    @Test
    @DisplayName("Update impurity from single CAS to multiple CAS returns 200")
    void update_returns200_when_updatingFromSingleToMultipleCas() throws Exception {
        // Given - Create impurity with 1 CAS number
        Impurity impurity = impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));
        entityManager.flush(); // Ensure initial save is committed
        entityManager.clear(); // Clear persistence context

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead Compound"),
                Optional.of(List.of("7439-92-1", "7439-97-6", "301-04-2")), Optional.of("Now with multiple CAS"));

        // When & Then - THIS SHOULD FAIL with ConstraintViolationException on "7439-92-1"
        mockMvc.perform(put("/v1/impurities/{id}", impurity.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Lead Compound"))
                .andExpect(jsonPath("$.casNumbers").isArray()).andExpect(jsonPath("$.casNumbers.length()").value(3))
                .andExpect(jsonPath("$.casNumbers[0]").value("7439-92-1"))
                .andExpect(jsonPath("$.casNumbers[1]").value("7439-97-6"))
                .andExpect(jsonPath("$.casNumbers[2]").value("301-04-2"))
                .andExpect(jsonPath("$.comment").value("Now with multiple CAS"));

        entityManager.flush(); // Force flush - THIS WILL TRIGGER THE BUG

        // Verify database state - should have 3 CAS numbers now
        Impurity updated = impurityRepository.findById(impurity.getId()).orElseThrow();
        assertThat(updated.getCasNumbers()).hasSize(3);
        assertThat(updated.getCasNumbers()).extracting(ImpurityCasNumber::getCasNumberValue)
                .containsExactlyInAnyOrder("7439-92-1", "7439-97-6", "301-04-2");
    }

    @Test
    @DisplayName("Update impurity from multiple CAS to different multiple CAS returns 200")
    void update_returns200_when_updatingMultipleCasNumbers() throws Exception {
        // Given - Create impurity with 2 CAS numbers
        Impurity impurity = impurityRepository
                .save(createImpurityWithCasNumbers("Mercury Compound", "Heavy metal", "7439-97-6", "10045-94-0"));
        entityManager.flush(); // Ensure initial save is committed
        entityManager.clear(); // Clear persistence context

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Mercury Compound"),
                Optional.of(List.of("7439-97-6", "10045-94-0", "1344-48-5")),
                Optional.of("Updated with different CAS"));

        // When & Then - THIS SHOULD FAIL with ConstraintViolationException on overlapping CAS
        mockMvc.perform(put("/v1/impurities/{id}", impurity.getId()).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.casNumbers.length()").value(3));

        entityManager.flush(); // Force flush - THIS WILL TRIGGER THE BUG

        // Verify database state - orphan removal should have deleted old CAS, added new ones
        Impurity updated = impurityRepository.findById(impurity.getId()).orElseThrow();
        assertThat(updated.getCasNumbers()).hasSize(3);
        assertThat(updated.getCasNumbers()).extracting(ImpurityCasNumber::getCasNumberValue)
                .containsExactlyInAnyOrder("7439-97-6", "10045-94-0", "1344-48-5");
    }

    @Test
    @DisplayName("Update returns 404 when impurity not found")
    void update_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRequest(Optional.of("Lead (Updated)"), Optional.empty(), Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/impurities/{id}", id).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("Delete impurity returns 204 when authenticated as sysadmin")
    void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
        // Given - Create impurity in database
        Impurity impurity = impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", impurity.getId()).headers(headers))
                .andExpect(status().isNoContent());

        // Verify database state - impurity should be deleted
        assertThat(impurityRepository.findById(impurity.getId())).isEmpty();
    }

    @Test
    @DisplayName("Delete impurity with multiple CAS numbers returns 204")
    void delete_returns204_when_impurityHasMultipleCasNumbers() throws Exception {
        // Given - Create impurity with 3 CAS numbers
        Impurity impurity = impurityRepository.save(
                createImpurityWithCasNumbers("Lead Compound", "Heavy metal", "7439-92-1", "7439-97-6", "301-04-2"));
        HttpHeaders headers = authHelper.sysadminHeaders();

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", impurity.getId()).headers(headers))
                .andExpect(status().isNoContent());

        // Verify database state - impurity and all CAS numbers should be deleted (cascade)
        assertThat(impurityRepository.findById(impurity.getId())).isEmpty();
    }

    @Test
    @DisplayName("Delete returns 404 when impurity not found")
    void delete_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", id).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("Delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        // Given - Create impurity in database
        Impurity impurity = impurityRepository.save(createImpurityWithCasNumbers("Lead", "Heavy metal", "7439-92-1"));

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{id}", impurity.getId())).andExpect(status().isUnauthorized());

        // Verify impurity still exists
        assertThat(impurityRepository.findById(impurity.getId())).isPresent();
    }
}
