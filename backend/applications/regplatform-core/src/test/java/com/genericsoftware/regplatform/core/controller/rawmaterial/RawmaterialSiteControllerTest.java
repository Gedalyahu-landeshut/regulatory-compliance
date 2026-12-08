package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialSiteService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for RawmaterialSiteController.
 *
 * <p>
 * Tests REST endpoints with mocked service layer, authentication, validation, and error handling.
 *
 * @since 1.0
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("RawmaterialSiteController Tests")
class RawmaterialSiteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RawmaterialSiteService service;

    @Test
    @DisplayName("create returns 201 when authenticated as sysadmin")
    void create_returns201_when_authenticatedAsSysadmin() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID siteId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        String rawmaterialCode = "RM001";
        BigDecimal pricePerUnit = new BigDecimal("10.5000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(siteId, rawmaterialCode, pricePerUnit, unitId, null, null);
        var response = new RawmaterialSiteResponse(UUID.randomUUID(), rawmaterialId, siteId, rawmaterialCode, "SITE001",
                "Test Site", pricePerUnit, unitId, "KG", "Kilogram", null, null, null, null,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId))).thenReturn(response);

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.siteId").value(siteId.toString()))
                .andExpect(jsonPath("$.rawmaterialCode").value(rawmaterialCode))
                .andExpect(jsonPath("$.siteCode").value("SITE001")).andExpect(jsonPath("$.siteName").value("Test Site"))
                .andExpect(jsonPath("$.unitCode").value("KG")).andExpect(jsonPath("$.unitName").value("Kilogram"));

        verify(service).create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId));
    }

    @Test
    @DisplayName("create returns 401 when not authenticated")
    void create_returns401_when_notAuthenticated() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        var request = new CreateRawmaterialSiteRequest(UUID.randomUUID(), "RM001", null, null, null, null);

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("getById returns 200 when association exists and authenticated")
    void getById_returns200_when_associationExistsAndAuthenticated() throws Exception {
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        UUID refSiteId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        String rawmaterialCode = "RM001";
        BigDecimal pricePerUnit = new BigDecimal("10.5000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        var response = new RawmaterialSiteResponse(siteId, rawmaterialId, refSiteId, rawmaterialCode, "SITE001",
                "Test Site", pricePerUnit, unitId, "KG", "Kilogram", null, null, null, null,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.getById(rawmaterialId, siteId)).thenReturn(response);

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(siteId.toString()))
                .andExpect(jsonPath("$.rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$.siteId").value(refSiteId.toString()))
                .andExpect(jsonPath("$.rawmaterialCode").value(rawmaterialCode))
                .andExpect(jsonPath("$.siteCode").value("SITE001")).andExpect(jsonPath("$.siteName").value("Test Site"))
                .andExpect(jsonPath("$.unitCode").value("KG")).andExpect(jsonPath("$.unitName").value("Kilogram"));

        // Both path variables reach the service: the association must belong to the raw material
        // named in the URL, so a GET cannot address another raw material's row.
        verify(service).getById(rawmaterialId, siteId);
    }

    @Test
    @DisplayName("getById returns 404 when association not found")
    void getById_returns404_when_associationNotFound() throws Exception {
        UUID siteId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        when(service.getById(rawmaterialId, siteId))
                .thenThrow(new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", siteId));

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Raw material site with ID '00000000-0000-0000-0000-000000000000' not found"));

        verify(service).getById(rawmaterialId, siteId);
    }

    @Test
    @DisplayName("update returns 200 when authenticated as sysadmin")
    void update_returns200_when_authenticatedAsSysadmin() throws Exception {
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        UUID newSiteId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        BigDecimal pricePerUnit = new BigDecimal("12.7500");
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialSiteRequest(Optional.of(newSiteId), Optional.of("RM002"), pricePerUnit,
                Optional.of(unitId), Optional.empty(), Optional.of("EUR"));
        var response = new RawmaterialSiteResponse(siteId, rawmaterialId, newSiteId, "RM002", "SITE002", "Updated Site",
                pricePerUnit, unitId, "KG", "Kilogram", null, null, "EUR", "Euro", ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.siteId").value(newSiteId.toString()))
                .andExpect(jsonPath("$.rawmaterialCode").value("RM002"));

        verify(service).update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));
    }

    @Test
    @DisplayName("update returns 400 with the MP-656 message when a price has no currency or unit")
    void update_returns400_when_priceHasNoCurrencyOrUnit() throws Exception {
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("RM002"),
                new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        doThrow(new BusinessRuleException("exception.rawmaterial.site.price.requires.currency.and.unit")).when(service)
                .update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail")
                        .value("Currency and price unit are required when a standard price is set"));

        verify(service).update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));
    }

    @Test
    @DisplayName("update returns the French MP-656 message when Accept-Language is fr")
    void update_returnsFrenchMessage_when_acceptLanguageIsFr() throws Exception {
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "fr");
        var request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("RM002"),
                new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        doThrow(new BusinessRuleException("exception.rawmaterial.site.price.requires.currency.and.unit")).when(service)
                .update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));

        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Échec de la validation")).andExpect(jsonPath("$.detail")
                        .value("Devise et unité de prix obligatoires si un prix standard est renseigné"));

        verify(service).update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));
    }

    @Test
    @DisplayName("create returns 400 with the MP-656 message when a price has no currency or unit")
    void create_returns400_when_priceHasNoCurrencyOrUnit() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID siteId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(siteId, "RM001", new BigDecimal("10.0000"), null, null, null);

        when(service.create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId)))
                .thenThrow(new BusinessRuleException("exception.rawmaterial.site.price.requires.currency.and.unit"));

        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail")
                        .value("Currency and price unit are required when a standard price is set"));

        verify(service).create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId));
    }

    @Test
    @DisplayName("getAllByRawmaterialId returns 200 with list of sites for rawmaterial")
    void getAllByRawmaterialId_returns200_when_sitesExist() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        UUID siteId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        BigDecimal pricePerUnit = new BigDecimal("10.5000");
        HttpHeaders headers = authHelper.sysadminHeaders();
        var site = new RawmaterialSiteResponse(UUID.randomUUID(), rawmaterialId, siteId, "RM001", "SITE001",
                "Test Site", pricePerUnit, unitId, "KG", "Kilogram", null, null, null, null,
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.getAllByRawmaterialId(rawmaterialId)).thenReturn(List.of(site));

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].rawmaterialId").value(rawmaterialId.toString()))
                .andExpect(jsonPath("$[0].siteId").value(siteId.toString()));

        verify(service).getAllByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("getAllByRawmaterialId returns 200 with empty list when no sites exist")
    void getAllByRawmaterialId_returns200_when_noSitesExist() throws Exception {
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        when(service.getAllByRawmaterialId(rawmaterialId)).thenReturn(List.of());

        mockMvc.perform(get("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$").isEmpty());

        verify(service).getAllByRawmaterialId(rawmaterialId);
    }

    @Test
    @DisplayName("delete returns 204 when association exists and authenticated")
    void delete_returns204_when_associationExists() throws Exception {
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();

        mockMvc.perform(
                delete("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers))
                .andExpect(status().isNoContent());

        verify(service).delete(rawmaterialId, siteId);
    }

    @Test
    @DisplayName("delete returns 404 when association not found")
    void delete_returns404_when_associationNotFound() throws Exception {
        UUID siteId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        doThrow(new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", siteId)).when(service)
                .delete(rawmaterialId, siteId);

        mockMvc.perform(
                delete("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"));

        verify(service).delete(rawmaterialId, siteId);
    }

    // ========================================================================
    // Price bounds — mirroring price_per_unit numeric(10,4)
    // ========================================================================

    @Test
    @DisplayName("create returns 400 when the standard price is negative")
    void create_returns400_when_priceIsNegative() throws Exception {
        // Given - nothing rejected a negative price before; -5 persisted as -5.0000.
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(UUID.randomUUID(), "RM001", new BigDecimal("-5.0000"),
                UUID.randomUUID(), null, "EUR");

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("create returns 400 when the standard price exceeds the column's precision")
    void create_returns400_when_priceExceedsColumnPrecision() throws Exception {
        // Given - price_per_unit is numeric(10,4): seven integer digits overflowed the column and
        // surfaced as an unhandled 500.
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(UUID.randomUUID(), "RM001", new BigDecimal("1000000.0000"),
                UUID.randomUUID(), null, "EUR");

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("update returns 400 when the standard price is negative")
    void update_returns400_when_priceIsNegative() throws Exception {
        // Given - the update record carries the same bounds as the create record.
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("RM002"),
                new BigDecimal("-0.0001"), Optional.of(UUID.randomUUID()), Optional.empty(), Optional.of("EUR"));

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("create returns 201 when the standard price is exactly zero")
    void create_returns201_when_priceIsZero() throws Exception {
        // Given - zero is a legal standard price (a free sample), so the lower bound is inclusive.
        UUID rawmaterialId = UUID.randomUUID();
        UUID siteId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(siteId, "RM001", new BigDecimal("0.0000"), unitId, null, "EUR");
        var response = new RawmaterialSiteResponse(UUID.randomUUID(), rawmaterialId, siteId, "RM001", "SITE001",
                "Test Site", new BigDecimal("0.0000"), unitId, "KG", "Kilogram", null, null, "EUR", "Euro",
                ZonedDateTime.now(ZoneId.of("UTC")), ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.pricePerUnit").value(0.0));

        verify(service).create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId));
    }

    @Test
    @DisplayName("update binds an omitted unit and currency as absent, and an omitted price as null")
    void update_bindsAbsentComponents_when_bodyOmitsPricingKeys() throws Exception {
        // Given - a RAW body rather than a serialised record: every other test here writes a fully
        // populated record, which can never exercise the omitted-key arm. This pins the wire
        // contract through Spring Boot's own ObjectMapper, not a hand-built one.
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var response = new RawmaterialSiteResponse(siteId, rawmaterialId, UUID.randomUUID(), "RM-PARTIAL", "SITE001",
                "Test Site", null, null, null, null, null, null, null, null, ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class)))
                .thenReturn(response);

        // When
        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rawmaterialCode\":\"RM-PARTIAL\"}"))
                .andExpect(status().isOk());

        // Then - the unit and the currency reach the service as empty Optionals, which the mapper
        // skips, so a partial body cannot wipe them. Only the price arrives as a null clear.
        ArgumentCaptor<UpdateRawmaterialSiteRequest> captor =
                ArgumentCaptor.forClass(UpdateRawmaterialSiteRequest.class);
        verify(service).update(eq(rawmaterialId), eq(siteId), captor.capture());
        assertThat(captor.getValue().rawmaterialCode()).contains("RM-PARTIAL");
        assertThat(captor.getValue().unitId()).isEmpty();
        assertThat(captor.getValue().currencyCode()).isEmpty();
        assertThat(captor.getValue().siteId()).isEmpty();
        assertThat(captor.getValue().supplierCompanyId()).isEmpty();
        assertThat(captor.getValue().pricePerUnit()).isNull();
    }

    // ========================================================================
    // Field shapes — rawmaterial_code varchar(100) and currency.code's 3 letters
    // ========================================================================

    @Test
    @DisplayName("create returns 400 when the raw material code is one character past the column")
    void create_returns400_when_rawmaterialCodeExceedsColumnLength() throws Exception {
        // Given - the column is varchar(100) and nothing on the request record said so, so 101
        // characters reached the database.
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(UUID.randomUUID(), "X".repeat(101), null, null, null, null);

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("update returns 400 when the raw material code is one character past the column")
    void update_returns400_when_rawmaterialCodeExceedsColumnLength() throws Exception {
        // Given - the constraint sits INSIDE the Optional, so this also pins that a container
        // element constraint is actually applied rather than silently ignored.
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("X".repeat(101)), null,
                Optional.empty(), Optional.empty(), Optional.empty());

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("update accepts a raw material code of exactly the column length")
    void update_returns200_when_rawmaterialCodeIsExactlyColumnLength() throws Exception {
        // Given - the inclusive boundary. Without it an off-by-one @Size(max = 99) would pass
        // every rejection test above.
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        String maximalCode = "X".repeat(100);
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of(maximalCode), null,
                Optional.empty(), Optional.empty(), Optional.empty());
        var response = new RawmaterialSiteResponse(siteId, rawmaterialId, UUID.randomUUID(), maximalCode, "SITE001",
                "Test Site", null, null, null, null, null, null, null, null, ZonedDateTime.now(ZoneId.of("UTC")),
                ZonedDateTime.now(ZoneId.of("UTC")), "sysadmin", "sysadmin");

        when(service.update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rawmaterialCode").value(maximalCode));

        verify(service).update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));
    }

    @Test
    @DisplayName("update returns 400 when the currency code is blank")
    void update_returns400_when_currencyCodeIsBlank() throws Exception {
        // Given - a blank code with no price slipped past the pricing rule and reached
        // fk_rawmaterial_site_currency as an opaque 500.
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        // When & Then - a raw body, so the blank survives serialisation exactly as a client sends it
        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content("{\"currencyCode\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("create returns 400 with the unit-type message when a price uses a unit of length")
    void create_returns400_when_pricedUnitIsNotWeightOrVolume() throws Exception {
        // Given - the PO rule reaching the wire. The detail is asserted in full so this cannot
        // pass on the triplet rule's message, which is the other 400 this endpoint produces.
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        var request = new CreateRawmaterialSiteRequest(UUID.randomUUID(), "RM001", new BigDecimal("10.0000"),
                UUID.randomUUID(), null, "EUR");

        when(service.create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId))).thenThrow(
                new BusinessRuleException("exception.rawmaterial.site.price.unit.type.not.allowed", "Metre"));

        // When & Then
        mockMvc.perform(post("/v1/raw-materials/{rawmaterialId}/sites", rawmaterialId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.detail").value(
                        "Price unit 'Metre' is not allowed: a standard price can only be expressed in a unit of weight or volume"));

        verify(service).create(any(CreateRawmaterialSiteRequest.class), eq(rawmaterialId));
    }

    @Test
    @DisplayName("update returns the French unit-type message when Accept-Language is fr")
    void update_returnsFrenchUnitTypeMessage_when_acceptLanguageIsFr() throws Exception {
        // Given - the key is new in this round, so both locale files are pinned here; an
        // English-only key would render as the raw key for a French user.
        UUID siteId = UUID.randomUUID();
        UUID rawmaterialId = UUID.randomUUID();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "fr");
        var request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("RM002"),
                new BigDecimal("10.0000"), Optional.of(UUID.randomUUID()), Optional.empty(), Optional.of("EUR"));

        doThrow(new BusinessRuleException("exception.rawmaterial.site.price.unit.type.not.allowed", "Mètre"))
                .when(service).update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));

        // When & Then
        mockMvc.perform(put("/v1/raw-materials/{rawmaterialId}/sites/{siteId}", rawmaterialId, siteId).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Échec de la validation")).andExpect(jsonPath("$.detail").value(
                        "L'unité de prix 'Mètre' n'est pas autorisée : un prix standard ne peut être exprimé qu'en unité de poids ou de volume"));

        verify(service).update(eq(rawmaterialId), eq(siteId), any(UpdateRawmaterialSiteRequest.class));
    }
}
