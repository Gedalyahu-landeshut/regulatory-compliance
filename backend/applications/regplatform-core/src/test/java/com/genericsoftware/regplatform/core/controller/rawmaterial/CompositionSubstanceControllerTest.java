package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.IngredientCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateAllergenRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateIngredientRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.service.rawmaterial.AllergenCompositionService;
import com.genericsoftware.regplatform.core.service.rawmaterial.IngredientCompositionService;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for {@link CompositionSubstanceController} with a mocked service layer, covering MP-731 AC4: a
 * breach of the "% used" rule has to reach the caller as a 400 whose RFC 7807 {@code detail} is the rule's own message,
 * localized from the {@code Accept-Language} header.
 *
 * <p>
 * This is the only layer where that is actually provable. A unit test on the service shows the right {@code messageKey}
 * is thrown and a message-bundle test shows the key resolves in both languages, but neither exercises
 * {@code GlobalExceptionHandler}, the HTTP status it derives from {@link BusinessRuleException}, the ProblemDetail body
 * it builds, or the locale negotiation on these three write routes. The mocked services therefore throw the real
 * exception with the real key, which is exactly what the handler sees in production.
 *
 * <p>
 * Each of the three write routes is asserted once with {@code Accept-Language: en} and once with
 * {@code Accept-Language: fr}, on the exact rendered string rather than a substring, plus one legal body carrying no
 * percentage at all so the rule is shown not to refuse the empty case (AC3).
 *
 * @see com.genericsoftware.regplatform.core.service.rawmaterial.CompositionPercentageValidator
 * @see com.genericsoftware.regplatform.core.exception.GlobalExceptionHandler
 * @since 4.6
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("CompositionSubstanceController MP-731 Tests")
class CompositionSubstanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IngredientCompositionService ingredientService;

    @MockitoBean
    private AllergenCompositionService allergenService;

    @MockitoBean
    private SubstanceRepository substanceRepository;

    @MockitoBean
    private SubstanceClassAssignmentRepository classAssignmentRepository;

    private static final UUID RAW_MATERIAL_ID = UUID.randomUUID();
    private static final UUID COMPOSITION_ID = UUID.randomUUID();
    private static final UUID SUBSTANCE_ID = UUID.randomUUID();
    private static final UUID INGREDIENT_ID = UUID.randomUUID();
    private static final UUID ALLERGEN_ID = UUID.randomUUID();

    private static final String SUBSTANCES_PATH =
            "/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/substances";
    private static final String INGREDIENT_PATH =
            "/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients/{ingredientId}";
    private static final String ALLERGEN_PATH =
            "/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens/{allergenId}";

    private static final String REQUIRED_KEY = "exception.composition.percentage.used.required";
    private static final String ABOVE_MAX_KEY = "exception.composition.percentage.used.above.max";
    private static final String RANGE_KEY = "exception.composition.invalid.percentage.range";

    private static final String REQUIRED_EN =
            "The % used is required as soon as a minimum or maximum percentage is entered";
    private static final String REQUIRED_FR =
            "Le % utilisé est obligatoire dès qu'un pourcentage minimum ou maximum est saisi";
    private static final String ABOVE_MAX_EN = "The % used ('7') cannot be greater than the maximum percentage ('5')";
    private static final String ABOVE_MAX_FR =
            "Le % utilisé ('7') ne peut pas être supérieur au pourcentage maximum ('5')";
    private static final String RANGE_EN = "Minimum percentage ('5') cannot be greater than maximum percentage ('2')";
    private static final String RANGE_FR =
            "Le pourcentage minimum ('5') ne peut pas être supérieur au pourcentage maximum ('2')";

    private static final String TITLE_EN = "Validation Failed";
    private static final String TITLE_FR = "Échec de la validation";

    // ------------------------------------------------------------------------------------------------------------
    // POST /v1/raw-materials/{id}/composition/{id}/substances
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC4: adding a substance with a min and a max but no % used returns 400 with the English detail")
    void addSubstance_returns400WithEnglishDetail_when_minAndMaxAreGivenWithoutUsed() throws Exception {
        // Given
        HttpHeaders headers = headersFor("en");
        givenTheSubstanceExists();
        when(ingredientService.addIngredient(eq(COMPOSITION_ID), any(AddSubstanceRequest.class), anyString()))
                .thenThrow(new BusinessRuleException(REQUIRED_KEY));

        // When & Then
        mockMvc.perform(post(SUBSTANCES_PATH, RAW_MATERIAL_ID, COMPOSITION_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(addBody(null, "2", "5")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(TITLE_EN)).andExpect(jsonPath("$.detail").value(REQUIRED_EN));

        verify(ingredientService).addIngredient(eq(COMPOSITION_ID), any(AddSubstanceRequest.class), anyString());
    }

    @Test
    @DisplayName("AC4: adding a substance with a min and a max but no % used returns 400 with the French detail")
    void addSubstance_returns400WithFrenchDetail_when_minAndMaxAreGivenWithoutUsed() throws Exception {
        // Given
        HttpHeaders headers = headersFor("fr");
        givenTheSubstanceExists();
        when(ingredientService.addIngredient(eq(COMPOSITION_ID), any(AddSubstanceRequest.class), anyString()))
                .thenThrow(new BusinessRuleException(REQUIRED_KEY));

        // When & Then
        mockMvc.perform(post(SUBSTANCES_PATH, RAW_MATERIAL_ID, COMPOSITION_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(addBody(null, "2", "5")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(TITLE_FR)).andExpect(jsonPath("$.detail").value(REQUIRED_FR));

        verify(ingredientService).addIngredient(eq(COMPOSITION_ID), any(AddSubstanceRequest.class), anyString());
    }

    @Test
    @DisplayName("AC3: adding a substance with no percentage at all returns 201")
    void addSubstance_returns201_when_noPercentageIsGivenAtAll() throws Exception {
        // Given
        HttpHeaders headers = headersFor("en");
        givenTheSubstanceExists();
        when(ingredientService.addIngredient(eq(COMPOSITION_ID), any(AddSubstanceRequest.class), anyString()))
                .thenReturn(ingredientResponse(null, null, null));

        // When & Then
        mockMvc.perform(post(SUBSTANCES_PATH, RAW_MATERIAL_ID, COMPOSITION_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(addBody(null, null, null)))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(INGREDIENT_ID.toString()))
                .andExpect(jsonPath("$.percentageUsed").doesNotExist());

        verify(ingredientService).addIngredient(eq(COMPOSITION_ID), any(AddSubstanceRequest.class), anyString());
    }

    @Test
    @DisplayName("Adding a substance returns 401 when not authenticated")
    void addSubstance_returns401_when_notAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(post(SUBSTANCES_PATH, RAW_MATERIAL_ID, COMPOSITION_ID).contentType(MediaType.APPLICATION_JSON)
                .content(addBody(null, null, null))).andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------------------------------------------------
    // PUT /v1/raw-materials/{id}/composition/{id}/ingredients/{id}
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC4: updating an ingredient with a % used above the max returns 400 with the English detail")
    void updateIngredient_returns400WithEnglishDetail_when_usedIsAboveTheMax() throws Exception {
        // Given
        HttpHeaders headers = headersFor("en");
        when(ingredientService.updateIngredient(eq(INGREDIENT_ID), any(UpdateIngredientRequest.class), anyString()))
                .thenThrow(new BusinessRuleException(ABOVE_MAX_KEY, new BigDecimal("7"), new BigDecimal("5")));

        // When & Then
        mockMvc.perform(put(INGREDIENT_PATH, RAW_MATERIAL_ID, COMPOSITION_ID, INGREDIENT_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(updateIngredientBody("7", "2", "5")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(TITLE_EN)).andExpect(jsonPath("$.detail").value(ABOVE_MAX_EN));

        verify(ingredientService).updateIngredient(eq(INGREDIENT_ID), any(UpdateIngredientRequest.class), anyString());
    }

    @Test
    @DisplayName("AC4: updating an ingredient with a % used above the max returns 400 with the French detail")
    void updateIngredient_returns400WithFrenchDetail_when_usedIsAboveTheMax() throws Exception {
        // Given
        HttpHeaders headers = headersFor("fr");
        when(ingredientService.updateIngredient(eq(INGREDIENT_ID), any(UpdateIngredientRequest.class), anyString()))
                .thenThrow(new BusinessRuleException(ABOVE_MAX_KEY, new BigDecimal("7"), new BigDecimal("5")));

        // When & Then
        mockMvc.perform(put(INGREDIENT_PATH, RAW_MATERIAL_ID, COMPOSITION_ID, INGREDIENT_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(updateIngredientBody("7", "2", "5")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(TITLE_FR)).andExpect(jsonPath("$.detail").value(ABOVE_MAX_FR));

        verify(ingredientService).updateIngredient(eq(INGREDIENT_ID), any(UpdateIngredientRequest.class), anyString());
    }

    @Test
    @DisplayName("AC3: updating an ingredient with the three percentages emptied returns 200")
    void updateIngredient_returns200_when_noPercentageIsGivenAtAll() throws Exception {
        // Given
        HttpHeaders headers = headersFor("en");
        when(ingredientService.updateIngredient(eq(INGREDIENT_ID), any(UpdateIngredientRequest.class), anyString()))
                .thenReturn(ingredientResponse(null, null, null));

        // When & Then
        mockMvc.perform(put(INGREDIENT_PATH, RAW_MATERIAL_ID, COMPOSITION_ID, INGREDIENT_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(updateIngredientBody(null, null, null)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(INGREDIENT_ID.toString()))
                .andExpect(jsonPath("$.percentageUsed").doesNotExist());

        verify(ingredientService).updateIngredient(eq(INGREDIENT_ID), any(UpdateIngredientRequest.class), anyString());
    }

    // ------------------------------------------------------------------------------------------------------------
    // PUT /v1/raw-materials/{id}/composition/{id}/allergens/{id}
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC4: updating an allergen whose min is greater than its max returns 400 with the English detail")
    void updateAllergen_returns400WithEnglishDetail_when_minIsGreaterThanMax() throws Exception {
        // Given
        HttpHeaders headers = headersFor("en");
        when(allergenService.updateAllergen(eq(ALLERGEN_ID), any(UpdateAllergenRequest.class), anyString()))
                .thenThrow(new BusinessRuleException(RANGE_KEY, new BigDecimal("5"), new BigDecimal("2")));

        // When & Then
        mockMvc.perform(put(ALLERGEN_PATH, RAW_MATERIAL_ID, COMPOSITION_ID, ALLERGEN_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(updateAllergenBody("3", "5", "2")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(TITLE_EN)).andExpect(jsonPath("$.detail").value(RANGE_EN));

        verify(allergenService).updateAllergen(eq(ALLERGEN_ID), any(UpdateAllergenRequest.class), anyString());
    }

    @Test
    @DisplayName("AC4: updating an allergen whose min is greater than its max returns 400 with the French detail")
    void updateAllergen_returns400WithFrenchDetail_when_minIsGreaterThanMax() throws Exception {
        // Given
        HttpHeaders headers = headersFor("fr");
        when(allergenService.updateAllergen(eq(ALLERGEN_ID), any(UpdateAllergenRequest.class), anyString()))
                .thenThrow(new BusinessRuleException(RANGE_KEY, new BigDecimal("5"), new BigDecimal("2")));

        // When & Then
        mockMvc.perform(put(ALLERGEN_PATH, RAW_MATERIAL_ID, COMPOSITION_ID, ALLERGEN_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(updateAllergenBody("3", "5", "2")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(TITLE_FR)).andExpect(jsonPath("$.detail").value(RANGE_FR));

        verify(allergenService).updateAllergen(eq(ALLERGEN_ID), any(UpdateAllergenRequest.class), anyString());
    }

    @Test
    @DisplayName("AC3: updating an allergen with the three percentages emptied returns 200")
    void updateAllergen_returns200_when_noPercentageIsGivenAtAll() throws Exception {
        // Given
        HttpHeaders headers = headersFor("en");
        when(allergenService.updateAllergen(eq(ALLERGEN_ID), any(UpdateAllergenRequest.class), anyString()))
                .thenReturn(allergenResponse());

        // When & Then
        mockMvc.perform(put(ALLERGEN_PATH, RAW_MATERIAL_ID, COMPOSITION_ID, ALLERGEN_ID).headers(headers)
                .contentType(MediaType.APPLICATION_JSON).content(updateAllergenBody(null, null, null)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(ALLERGEN_ID.toString()))
                .andExpect(jsonPath("$.percentageUsed").doesNotExist());

        verify(allergenService).updateAllergen(eq(ALLERGEN_ID), any(UpdateAllergenRequest.class), anyString());
    }

    /**
     * Authenticated sysadmin headers pinned to one language, so the asserted detail is the locale the test names and
     * not whatever the runner's default happens to be.
     *
     * @param language the {@code Accept-Language} value
     * @return the request headers
     */
    private HttpHeaders headersFor(String language) {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", language);
        return headers;
    }

    /**
     * Stubs the substance lookup the POST route performs before it routes to a service. The substance carries no
     * ALLERGEN class assignment, so the request routes to the ingredient table.
     */
    private void givenTheSubstanceExists() {
        when(substanceRepository.findById(SUBSTANCE_ID))
                .thenReturn(Optional.of(Substance.builder().id(SUBSTANCE_ID).build()));
    }

    /**
     * The POST body, carrying exactly the three given percentages; a {@code null} is sent as an explicit JSON null.
     *
     * @param used the "% used", or null
     * @param min the minimum percentage, or null
     * @param max the maximum percentage, or null
     * @return the serialized request body
     * @throws Exception if serialization fails
     */
    private String addBody(String used, String min, String max) throws Exception {
        return objectMapper.writeValueAsString(new AddSubstanceRequest(SUBSTANCE_ID, null, decimal(used), decimal(min),
                decimal(max), null, null, null));
    }

    /**
     * The ingredient PUT body. The three percentages are plain nullable components with replacement semantics, so a
     * {@code null} reaches the server as an explicit JSON null and means "clear it".
     *
     * @param used the "% used", or null
     * @param min the minimum percentage, or null
     * @param max the maximum percentage, or null
     * @return the serialized request body
     * @throws Exception if serialization fails
     */
    private String updateIngredientBody(String used, String min, String max) throws Exception {
        return objectMapper.writeValueAsString(new UpdateIngredientRequest(Optional.empty(), decimal(used),
                decimal(min), decimal(max), Optional.empty(), Optional.empty(), Optional.empty()));
    }

    /**
     * The allergen PUT body, with the same replacement semantics on the three percentages as
     * {@link #updateIngredientBody}.
     *
     * @param used the "% used", or null
     * @param min the minimum percentage, or null
     * @param max the maximum percentage, or null
     * @return the serialized request body
     * @throws Exception if serialization fails
     */
    private String updateAllergenBody(String used, String min, String max) throws Exception {
        return objectMapper.writeValueAsString(new UpdateAllergenRequest(Optional.empty(), decimal(used), decimal(min),
                decimal(max), Optional.empty(), Optional.empty(), Optional.empty()));
    }

    private static IngredientCompositionResponse ingredientResponse(String used, String min, String max) {
        return new IngredientCompositionResponse(INGREDIENT_ID, SUBSTANCE_ID, "Test EU Name", "Test US Name", List.of(),
                null, decimal(used), decimal(min), decimal(max), null, null, false, Map.of(), ZonedDateTime.now(),
                ZonedDateTime.now(), "sysadmin", "sysadmin");
    }

    private static AllergenCompositionResponse allergenResponse() {
        return new AllergenCompositionResponse(ALLERGEN_ID, SUBSTANCE_ID, "Test EU Name", "Test US Name", List.of(),
                null, null, null, null, null, null, List.of(), Map.of(), ZonedDateTime.now(), ZonedDateTime.now(),
                "sysadmin", "sysadmin");
    }

    private static BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
