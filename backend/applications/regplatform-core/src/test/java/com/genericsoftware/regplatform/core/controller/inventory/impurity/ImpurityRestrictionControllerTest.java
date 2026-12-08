package com.genericsoftware.regplatform.core.controller.inventory.impurity;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ConcentrationValueDto;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityRestrictionResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRestrictionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.impurity.RestrictionListResponse;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.inventory.impurity.ImpurityRestrictionService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for ImpurityRestrictionController with mocked service layer.
 *
 * <p>
 * Tests focus on HTTP request/response mapping, authentication, validation, and error handling. Service layer business
 * logic is mocked to isolate controller behavior.
 *
 * @since 1.7
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("ImpurityRestrictionController Tests")
class ImpurityRestrictionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ImpurityRestrictionService impurityRestrictionService;

    private ImpurityRestrictionResponse createTestRestrictionResponse(UUID id, UUID impurityId,
            String restrictionListCode, BigDecimal concentration, ConcentrationUnit unit) {
        RestrictionListResponse restrictionList = new RestrictionListResponse(UUID.randomUUID(),
                restrictionListCode + " Name", restrictionListCode + " Description", true,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");
        ConcentrationValueDto concentrationDto =
                concentration != null ? new ConcentrationValueDto(concentration, unit) : null;
        return new ImpurityRestrictionResponse(id, impurityId, "Lead", List.of("7439-92-1"), restrictionList,
                Collections.emptyList(), concentrationDto, null, ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");
    }

    @Test
    @DisplayName("Create restriction returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRestrictionRequest(UUID.randomUUID(), null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);
        var response = createTestRestrictionResponse(UUID.randomUUID(), impurityId, "IFRA_50", new BigDecimal("100.00"),
                ConcentrationUnit.PPM);

        when(impurityRestrictionService.create(eq(impurityId), any(CreateImpurityRestrictionRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/impurities/{impurityId}/restrictions", impurityId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.restrictionList.id").exists())
                .andExpect(jsonPath("$.restrictionList.name").value("IFRA_50 Name"))
                .andExpect(jsonPath("$.maxConcentration.value").value(100.00))
                .andExpect(jsonPath("$.maxConcentration.unit").value("PPM"));

        verify(impurityRestrictionService).create(eq(impurityId), any(CreateImpurityRestrictionRequest.class));
    }

    @Test
    @DisplayName("Create restriction returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        var request = new CreateImpurityRestrictionRequest(UUID.randomUUID(), null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        // When & Then
        mockMvc.perform(post("/v1/impurities/{impurityId}/restrictions", impurityId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Create restriction returns 404 when impurity not found")
    void create_returns404_when_impurityNotFound() throws Exception {
        // Given
        UUID impurityId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRestrictionRequest(UUID.randomUUID(), null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        when(impurityRestrictionService.create(eq(impurityId), any(CreateImpurityRestrictionRequest.class)))
                .thenThrow(new ResourceNotFoundException("exception.impurity.not.found.by.id", impurityId));

        // When & Then
        mockMvc.perform(post("/v1/impurities/{impurityId}/restrictions", impurityId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Impurity with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityRestrictionService).create(eq(impurityId), any(CreateImpurityRestrictionRequest.class));
    }

    @Test
    @DisplayName("Create restriction returns 409 when duplicate restriction exists")
    void create_returns409_when_duplicateRestrictionExists() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRestrictionRequest(UUID.randomUUID(), null,
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        when(impurityRestrictionService.create(eq(impurityId), any(CreateImpurityRestrictionRequest.class)))
                .thenThrow(new DuplicateResourceException("exception.duplicate.impurity.restriction", "Lead",
                        "IFRA 50th Amendment"));

        // When & Then
        mockMvc.perform(post("/v1/impurities/{impurityId}/restrictions", impurityId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"));

        verify(impurityRestrictionService).create(eq(impurityId), any(CreateImpurityRestrictionRequest.class));
    }

    @Test
    @DisplayName("Create restriction returns 400 when validation fails")
    void create_returns400_when_validationFails() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateImpurityRestrictionRequest(null, null, // Blank restriction list code
                new ConcentrationValueDto(new BigDecimal("100.00"), ConcentrationUnit.PPM), null);

        // When & Then
        mockMvc.perform(post("/v1/impurities/{impurityId}/restrictions", impurityId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    @DisplayName("FindAllByImpurityId returns 200 with page of restrictions when authenticated")
    void findAllByImpurityId_returns200_withPageOfRestrictions_when_authenticated() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        Pageable pageable = PageRequest.of(0, 20);

        List<ImpurityRestrictionResponse> restrictions = List.of(
                createTestRestrictionResponse(UUID.randomUUID(), impurityId, "IFRA_50", new BigDecimal("100.00"),
                        ConcentrationUnit.PPM),
                createTestRestrictionResponse(UUID.randomUUID(), impurityId, "CMR_1B", BigDecimal.ZERO,
                        ConcentrationUnit.PPM));
        Page<ImpurityRestrictionResponse> restrictionsPage =
                new PageImpl<>(restrictions, pageable, restrictions.size());

        when(impurityRestrictionService.findAllByImpurityId(eq(impurityId), eq(Optional.empty()), eq(Optional.empty()),
                any(Pageable.class))).thenReturn(restrictionsPage);

        // When & Then
        mockMvc.perform(get("/v1/impurities/{impurityId}/restrictions", impurityId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].restrictionList.id").exists())
                .andExpect(jsonPath("$.content[0].restrictionList.name").value("IFRA_50 Name"))
                .andExpect(jsonPath("$.content[1].restrictionList.id").exists())
                .andExpect(jsonPath("$.content[1].restrictionList.name").value("CMR_1B Name"))
                .andExpect(jsonPath("$.page.totalElements").value(2));

        verify(impurityRestrictionService).findAllByImpurityId(eq(impurityId), eq(Optional.empty()),
                eq(Optional.empty()), any(Pageable.class));
    }

    @Test
    @DisplayName("FindById returns 200 when restriction exists and authenticated")
    void findById_returns200_when_restrictionExistsAndAuthenticated() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = createTestRestrictionResponse(restrictionId, impurityId, "IFRA_50", new BigDecimal("100.00"),
                ConcentrationUnit.PPM);

        when(impurityRestrictionService.findById(impurityId, restrictionId)).thenReturn(response);

        // When & Then
        mockMvc.perform(
                get("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(restrictionId.toString()))
                .andExpect(jsonPath("$.impurityId").value(impurityId.toString()))
                .andExpect(jsonPath("$.restrictionList.id").exists())
                .andExpect(jsonPath("$.restrictionList.name").value("IFRA_50 Name"));

        verify(impurityRestrictionService).findById(impurityId, restrictionId);
    }

    @Test
    @DisplayName("FindById returns 404 when restriction not found")
    void findById_returns404_when_restrictionNotFound() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(impurityRestrictionService.findById(impurityId, restrictionId)).thenThrow(
                new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId));

        // When & Then
        mockMvc.perform(
                get("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Impurity restriction with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityRestrictionService).findById(impurityId, restrictionId);
    }

    @Test
    @DisplayName("Update restriction returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRestrictionRequest(Optional.empty(),
                Optional.of(new ConcentrationValueDto(new BigDecimal("50.00"), ConcentrationUnit.PPB)),
                Optional.empty());
        var response = createTestRestrictionResponse(restrictionId, impurityId, "IFRA_50", new BigDecimal("50.00"),
                ConcentrationUnit.PPB);

        when(impurityRestrictionService.update(eq(impurityId), eq(restrictionId),
                any(UpdateImpurityRestrictionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.maxConcentration.value").value(50.00))
                .andExpect(jsonPath("$.maxConcentration.unit").value("PPB"));

        verify(impurityRestrictionService).update(eq(impurityId), eq(restrictionId),
                any(UpdateImpurityRestrictionRequest.class));
    }

    @Test
    @DisplayName("Update returns 404 when restriction not found")
    void update_returns404_when_restrictionNotFound() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateImpurityRestrictionRequest(Optional.empty(),
                Optional.of(new ConcentrationValueDto(new BigDecimal("50.00"), ConcentrationUnit.PPB)),
                Optional.empty());

        when(impurityRestrictionService.update(eq(impurityId), eq(restrictionId),
                any(UpdateImpurityRestrictionRequest.class))).thenThrow(
                        new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId));

        // When & Then
        mockMvc.perform(put("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Impurity restriction with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityRestrictionService).update(eq(impurityId), eq(restrictionId),
                any(UpdateImpurityRestrictionRequest.class));
    }

    @Test
    @DisplayName("Delete restriction returns 204 when authenticated as sysadmin")
    void delete_returns204_when_authenticatedAsSysadmin() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        doNothing().when(impurityRestrictionService).delete(impurityId, restrictionId);

        // When & Then
        mockMvc.perform(
                delete("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId).headers(headers))
                .andExpect(status().isNoContent());

        verify(impurityRestrictionService).delete(impurityId, restrictionId);
    }

    @Test
    @DisplayName("Delete returns 404 when restriction not found")
    void delete_returns404_when_restrictionNotFound() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.impurity.restriction.not.found.by.id", restrictionId))
                .when(impurityRestrictionService).delete(impurityId, restrictionId);

        // When & Then
        mockMvc.perform(
                delete("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail")
                        .value("Impurity restriction with id '00000000-0000-0000-0000-000000000000' not found"));

        verify(impurityRestrictionService).delete(impurityId, restrictionId);
    }

    @Test
    @DisplayName("Delete returns 401 when not authenticated")
    void delete_returns401_when_notAuthenticated() throws Exception {
        // Given
        UUID impurityId = UUID.randomUUID();
        UUID restrictionId = UUID.randomUUID();

        // When & Then
        mockMvc.perform(delete("/v1/impurities/{impurityId}/restrictions/{id}", impurityId, restrictionId))
                .andExpect(status().isUnauthorized());
    }
}
