package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakPostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Multisourcing-group endpoints against real Keycloak authentication and a real PostgreSQL
 * database (MP-701).
 *
 * <p>
 * This layer exists to assert the things only a running application can answer: that the routes are authenticated at
 * all, that a refusal arrives as an RFC 7807 ProblemDetail with the right status, title, detail and field pointer, that
 * the same refusal is translated for a French caller, and that the audit fields the response contract declares non-null
 * actually arrive populated.
 *
 * <p>
 * The principal is a real Keycloak token throughout. Nothing here mocks a user, disables security or excludes the
 * security auto-configuration: faking the principal is exactly what this layer exists not to do.
 *
 * @since 1.0
 */
@KeycloakPostgresIntegrationTest
@DisplayName("MultisourcingGroupController Integration Tests")
class MultisourcingGroupControllerKeycloakPostgresIT {

    private static final String GROUPS_PATH = "/v1/multisourcing-groups";
    private static final String GROUP_PATH = "/v1/multisourcing-groups/{groupId}";
    private static final String MEMBERSHIP_PATH = "/v1/raw-materials/{rawMaterialId}/multisourcing-group";
    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    /**
     * U+00A0. Not whitespace by {@code Character.isWhitespace}, so {@code @NotBlank} and {@code String.strip()} both
     * leave it standing and only the service's wider normalisation empties it. A plain space would be rejected by
     * {@code @NotBlank} first and would never reach that branch.
     */
    private static final String NO_BREAK_SPACE = "\u00A0";

    /** The Group Code bound the PO fixed at 50 characters. */
    private static final int MAX_CODE_LENGTH = 50;

    /** The percentage both groupable fixtures record, so their compositions are identical. */
    private static final BigDecimal SHARED_PERCENTAGE = new BigDecimal("99.500000");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private MultisourcingGroupRepository groupRepository;

    @Autowired
    private MultisourcingGroupMemberRepository memberRepository;

    @Autowired
    private MultisourcingGroupCompositionRepository identityRepository;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private RawMaterialCompositionRepository compositionRepository;

    @Autowired
    private IngredientCompositionRepository ingredientCompositionRepository;

    @Autowired
    private RawmaterialManufacturerRepository manufacturerRepository;

    @Autowired
    private SubstanceRepository substanceRepository;

    @Autowired
    private InciRepository inciRepository;

    @Autowired
    private CompanyRepository companyRepository;

    private UUID rawMaterialId;
    private UUID sharedSubstanceId;

    /** Substances, INCI names and companies this method created, deleted by id in {@link #tearDown()}. */
    private final List<UUID> createdSubstanceIds = new ArrayList<>();
    private final List<UUID> createdInciIds = new ArrayList<>();
    private final List<UUID> createdCompanyIds = new ArrayList<>();

    @BeforeEach
    @Transactional
    void setUp() {
        deleteFixtures();

        // Substances, INCI names and companies are never cleared with deleteAll - those tables are shared with other
        // fixtures and all three carry a unique name - so every one created here is suffixed, and only the rows this
        // method created are deleted, by id, after it.
        sharedSubstanceId = newSubstance();

        // A raw material that satisfies both grouping preconditions: an ACTIVE composition holding one substance with
        // a recorded percentage, and a manufacturer assignment row.
        rawMaterialId = newGroupableRawMaterial(sharedSubstanceId, SHARED_PERCENTAGE);
    }

    /**
     * This class is not transactional, so every fixture row is committed to the shared PostgreSQL container. Clearing
     * after each method as well as before it keeps those rows from reaching the next test class — an
     * {@code ingredient_composition} row left behind blocks any later {@code substanceRepository.deleteAll()}.
     */
    @AfterEach
    @Transactional
    void tearDown() {
        deleteFixtures();
    }

    // ========================================================================
    // Authentication
    // ========================================================================

    @Test
    @DisplayName("POST returns 401 when not authenticated")
    void createGroup_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(post(GROUPS_PATH).contentType(MediaType.APPLICATION_JSON).content(createBody("MSG-1001")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET candidates returns 401 when not authenticated")
    void findCandidates_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get(MEMBERSHIP_PATH + "/candidates", rawMaterialId)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE returns 401 when not authenticated")
    void leaveGroup_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(delete(MEMBERSHIP_PATH, rawMaterialId)).andExpect(status().isUnauthorized());
    }

    // ========================================================================
    // The happy path, its Location header and its audit fields
    // ========================================================================

    @Test
    @DisplayName("POST creates the group with 201, a Location header, a member count of one and populated audit "
            + "fields when authenticated")
    void createGroup_returns201WithLocationAndAuditFields_whenAuthenticated() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.code").value("MSG-1001"))
                .andExpect(jsonPath("$.name").value("Glycerin 99.5%"))
                .andExpect(jsonPath("$.comment").value(nullValue())).andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.memberCount").value(1)).andExpect(jsonPath("$.createdDate").exists())
                .andExpect(jsonPath("$.createdBy").value("sysadmin"));
    }

    @Test
    @DisplayName("GET returns the group of a raw material with 200 once it has one")
    void getGroup_returns200_whenTheMaterialIsAMember() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());

        mockMvc.perform(get(MEMBERSHIP_PATH, rawMaterialId).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("MSG-1001")).andExpect(jsonPath("$.memberCount").value(1));
    }

    @Test
    @DisplayName("GET candidates returns an empty array when no group shares the material's composition")
    void findCandidates_returnsEmptyArray_whenNoGroupIsCompatible() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        mockMvc.perform(get(MEMBERSHIP_PATH + "/candidates", rawMaterialId).headers(headers)).andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("DELETE returns 204 and is idempotent: a material in no group answers the same success")
    void leaveGroup_returns204Twice_whenAuthenticated() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());

        // The real leave, then the retry a second tab or a re-submitted dialog sends
        mockMvc.perform(delete(MEMBERSHIP_PATH, rawMaterialId).headers(headers)).andExpect(status().isNoContent());
        mockMvc.perform(delete(MEMBERSHIP_PATH, rawMaterialId).headers(headers)).andExpect(status().isNoContent());

        // The group survives, deactivated rather than deleted
        mockMvc.perform(get(GROUPS_PATH).headers(headers).param("search", "MSG-1001")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1))).andExpect(jsonPath("$.content[0].active").value(false))
                .andExpect(jsonPath("$.content[0].memberCount").value(0));
    }

    // ========================================================================
    // Refusals - exact ProblemDetail assertions, in both locales
    // ========================================================================

    @Test
    @DisplayName("POST returns 400 with the #/code JSON Pointer when the Group Code is blank")
    void createGroup_returns400WithCodePointer_whenTheCodeIsBlank() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String body = """
                {
                    "rawMaterialId": "%s",
                    "code": "",
                    "name": null,
                    "comment": null
                }
                """.formatted(rawMaterialId);

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                .andExpect(jsonPath("$.errors", hasSize(1))).andExpect(jsonPath("$.errors[0].pointer").value("#/code"))
                .andExpect(jsonPath("$.errors[0].detail").value("Group Code is required"));
    }

    @Test
    @DisplayName("POST returns 409 Duplicate Resource with the English duplicate-code message and the messageKey "
            + "discriminator when the Group Code is already taken in another letter case")
    void createGroup_returns409InEnglish_whenTheCodeIsTaken() throws Exception {
        groupRepository.save(MultisourcingGroup.builder().code("MSG-1001").build());

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("msg-1001"))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource")).andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Group Code 'msg-1001' already exists. Choose another one."))
                .andExpect(jsonPath("$.messageKey").value("exception.duplicate.multisourcing.group.code"));
    }

    @Test
    @DisplayName("POST returns the French duplicate-code message for a French caller, with the same messageKey")
    void createGroup_returns409InFrench_whenTheCodeIsTaken() throws Exception {
        groupRepository.save(MultisourcingGroup.builder().code("MSG-1001").build());

        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "fr");

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("msg-1001"))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(
                        jsonPath("$.detail").value("Le code de groupe 'msg-1001' existe déjà. Choisissez-en un autre."))
                .andExpect(jsonPath("$.messageKey").value("exception.duplicate.multisourcing.group.code"));
    }

    @Test
    @DisplayName("GET returns 404 Resource Not Found when the raw material belongs to no group")
    void getGroup_returns404_whenTheMaterialBelongsToNoGroup() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");

        mockMvc.perform(get(MEMBERSHIP_PATH, rawMaterialId).headers(headers)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Raw material with ID '" + rawMaterialId + "' does not belong to a Multisourcing group"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.not.found.for.rawmaterial"));
    }

    @Test
    @DisplayName("POST returns 404 Resource Not Found when the body's rawMaterialId names no raw material")
    void createGroup_returns404_whenTheRawMaterialDoesNotExist() throws Exception {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        String body = """
                {
                    "rawMaterialId": "%s",
                    "code": "MSG-1001",
                    "name": null,
                    "comment": null
                }
                """.formatted(UNKNOWN_ID);

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Raw material with ID '" + UNKNOWN_ID + "' not found"))
                .andExpect(jsonPath("$.messageKey").value("exception.raw.material.not.found.by.id"));
    }

    // ========================================================================
    // PUT - joining an existing group
    // ========================================================================

    @Test
    @DisplayName("PUT returns 200 with the joined group and a member count of two when the compositions are identical")
    void joinGroup_returns200WithTwoMembers_whenTheCompositionsAreIdentical() throws Exception {
        HttpHeaders headers = englishSysadminHeaders();
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());
        UUID groupId = soleGroupId();
        UUID joiner = newGroupableRawMaterial(sharedSubstanceId, SHARED_PERCENTAGE);

        mockMvc.perform(put(MEMBERSHIP_PATH, joiner).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(joinBody(groupId))).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(groupId.toString())).andExpect(jsonPath("$.code").value("MSG-1001"))
                .andExpect(jsonPath("$.active").value(true)).andExpect(jsonPath("$.memberCount").value(2));
    }

    @Test
    @DisplayName("PUT returns 400 with the incompatible-composition key when the target group's identity differs")
    void joinGroup_returns400WithIncompatibleKey_whenTheIdentitiesDiffer() throws Exception {
        HttpHeaders headers = englishSysadminHeaders();
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());
        UUID groupId = soleGroupId();

        // A groupable material whose composition holds a different substance entirely
        UUID stranger = newGroupableRawMaterial(newSubstance(), SHARED_PERCENTAGE);

        mockMvc.perform(put(MEMBERSHIP_PATH, stranger).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(joinBody(groupId))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail")
                        .value("Multisourcing group 'MSG-1001' is no longer compatible with the raw material's "
                                + "composition"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.incompatible.composition"));
    }

    @Test
    @DisplayName("PUT returns 400 with the inactive key when the target group lost its last member")
    void joinGroup_returns400WithInactiveKey_whenTheTargetGroupIsRetired() throws Exception {
        HttpHeaders headers = englishSysadminHeaders();
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());
        UUID groupId = soleGroupId();
        mockMvc.perform(delete(MEMBERSHIP_PATH, rawMaterialId).headers(headers)).andExpect(status().isNoContent());

        UUID latecomer = newGroupableRawMaterial(sharedSubstanceId, SHARED_PERCENTAGE);

        // A retired group keeps its Group Code and must never be rejoinable under it
        mockMvc.perform(put(MEMBERSHIP_PATH, latecomer).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(joinBody(groupId))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail")
                        .value("Multisourcing group 'MSG-1001' is inactive and cannot be " + "joined"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.inactive"));
    }

    // ========================================================================
    // PATCH - the identity edit and its clearable fields (AC-E1, AC-E2, AC-E3)
    // ========================================================================

    @Test
    @DisplayName("PATCH returns 200 and writes JSON null for a cleared Group Name and Comment")
    void updateIdentity_returns200WithNulledNameAndComment_whenTheBodyClearsThem() throws Exception {
        HttpHeaders headers = englishSysadminHeaders();
        String withBoth = """
                {
                    "rawMaterialId": "%s",
                    "code": "MSG-1001",
                    "name": "Glycerin 99.5%%",
                    "comment": "Three manufacturers"
                }
                """.formatted(rawMaterialId);
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON).content(withBoth))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.comment").value("Three manufacturers"));
        UUID groupId = soleGroupId();

        // An explicit null clears the name and a blank string clears the comment. This is the clearable-field
        // carve-out: with the house Optional<T> shape both would be silently discarded and the old values kept.
        String clearing = """
                {
                    "code": "MSG-1002",
                    "name": null,
                    "comment": "   "
                }
                """;

        mockMvc.perform(
                patch(GROUP_PATH, groupId).headers(headers).contentType(MediaType.APPLICATION_JSON).content(clearing))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("MSG-1002"))
                .andExpect(jsonPath("$.name").value(nullValue())).andExpect(jsonPath("$.comment").value(nullValue()))
                .andExpect(jsonPath("$.active").value(true)).andExpect(jsonPath("$.memberCount").value(1));
    }

    @Test
    @DisplayName("PATCH returns 409 with the duplicate-code key when another group already holds the Group Code")
    void updateIdentity_returns409_whenAnotherGroupHoldsTheCode() throws Exception {
        groupRepository.save(MultisourcingGroup.builder().code("MSG-2002").build());

        HttpHeaders headers = englishSysadminHeaders();
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());
        UUID groupId = groupRepository.findAll().stream().filter(group -> "MSG-1001".equals(group.getCode()))
                .findFirst().orElseThrow().getId();

        String body = """
                {
                    "code": "msg-2002",
                    "name": null,
                    "comment": null
                }
                """;

        mockMvc.perform(
                patch(GROUP_PATH, groupId).headers(headers).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Group Code 'msg-2002' already exists. Choose another one."))
                .andExpect(jsonPath("$.messageKey").value("exception.duplicate.multisourcing.group.code"));
    }

    // ========================================================================
    // The precondition refusals, on the wire, keyed by messageKey
    // ========================================================================

    @Test
    @DisplayName("POST returns 400 with the active-composition key when the raw material has no ACTIVE composition")
    void createGroup_returns400WithCompositionRequiredKey_whenThereIsNoActiveComposition() throws Exception {
        UUID bare = newRawMaterialWithManufacturerOnly();

        mockMvc.perform(post(GROUPS_PATH).headers(englishSysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                .content(createBodyFor(bare, "MSG-3001"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(
                        "Raw material with ID '" + bare + "' has no active INCI composition, so it cannot be grouped"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.active.composition.required"));
    }

    @Test
    @DisplayName("POST returns the French active-composition message for a French caller, with the same messageKey")
    void createGroup_returns400InFrench_whenThereIsNoActiveComposition() throws Exception {
        UUID bare = newRawMaterialWithManufacturerOnly();
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "fr");

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBodyFor(bare, "MSG-3001"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("La matière première avec l'ID '" + bare
                        + "' n'a pas de composition INCI active et ne peut donc pas être regroupée"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.active.composition.required"));
    }

    @Test
    @DisplayName("POST returns 400 with the composition-empty key when the ACTIVE composition holds no substance")
    void createGroup_returns400WithCompositionEmptyKey_whenTheActiveCompositionIsEmpty() throws Exception {
        UUID empty = newRawMaterialWithManufacturerOnly();
        newActiveComposition(empty);

        mockMvc.perform(post(GROUPS_PATH).headers(englishSysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                .content(createBodyFor(empty, "MSG-3002"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("The active INCI composition of raw material with ID '" + empty
                        + "' holds no substance, so it cannot be grouped"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.composition.empty"));
    }

    @Test
    @DisplayName("POST returns 400 naming the substance when a composition entry records no percentage")
    void createGroup_returns400WithPercentageRequiredKey_whenAnEntryHasNoPercentage() throws Exception {
        UUID blank = newRawMaterialWithManufacturerOnly();
        RawMaterialComposition composition = newActiveComposition(blank);
        UUID substanceId = newSubstance();
        addIngredient(composition, substanceId, null);

        mockMvc.perform(post(GROUPS_PATH).headers(englishSysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                .content(createBodyFor(blank, "MSG-3003"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("The active INCI composition of raw material with ID '" + blank
                        + "' records no percentage for substance '" + substanceId + "', so it cannot be grouped"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.percentage.required"));
    }

    @Test
    @DisplayName("POST returns 400 with the manufacturer key when no manufacturer assignment row exists")
    void createGroup_returns400WithManufacturerRequiredKey_whenThereIsNoManufacturer() throws Exception {
        UUID unmanufactured = rawMaterialRepository
                .save(RawMaterial.builder().commercialName("MSG no manufacturer " + UUID.randomUUID()).build()).getId();
        addIngredient(newActiveComposition(unmanufactured), sharedSubstanceId, SHARED_PERCENTAGE);

        mockMvc.perform(post(GROUPS_PATH).headers(englishSysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                .content(createBodyFor(unmanufactured, "MSG-3004"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Raw material with ID '" + unmanufactured
                        + "' has no manufacturer recorded, so it cannot be grouped"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.manufacturer.required"));
    }

    @Test
    @DisplayName("POST returns the French manufacturer message for a French caller, with the same messageKey")
    void createGroup_returns400InFrench_whenThereIsNoManufacturer() throws Exception {
        UUID unmanufactured = rawMaterialRepository
                .save(RawMaterial.builder().commercialName("MSG no manufacturer " + UUID.randomUUID()).build()).getId();
        addIngredient(newActiveComposition(unmanufactured), sharedSubstanceId, SHARED_PERCENTAGE);
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "fr");

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBodyFor(unmanufactured, "MSG-3004"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("La matière première avec l'ID '" + unmanufactured
                        + "' n'a pas de fabricant enregistré et ne peut donc pas être regroupée"))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.manufacturer.required"));
    }

    @Test
    @DisplayName("POST returns 409 with the already-member key when the raw material already belongs to a group")
    void createGroup_returns409WithAlreadyMemberKey_whenTheMaterialIsAlreadyGrouped() throws Exception {
        HttpHeaders headers = englishSysadminHeaders();
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-1001"))).andExpect(status().isCreated());

        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody("MSG-4001"))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource")).andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("This raw material already belongs to the Multisourcing group 'MSG-1001'. Leave that "
                                + "group first."))
                .andExpect(jsonPath("$.messageKey").value("exception.multisourcing.group.rawmaterial.already.member"));
    }

    // ========================================================================
    // The Group Code bounds: the 50-character boundary and the Unicode-space code
    // ========================================================================

    @Test
    @DisplayName("POST accepts a Group Code of exactly 50 characters and refuses one of 51")
    void createGroup_acceptsFiftyCharactersAndRefusesFiftyOne_whenTheCodeIsAtTheBound() throws Exception {
        HttpHeaders headers = englishSysadminHeaders();
        String atBound = "C".repeat(MAX_CODE_LENGTH);
        String overBound = "C".repeat(MAX_CODE_LENGTH + 1);

        // One over is refused on the field, so the dialog can place the error on Group Code
        mockMvc.perform(post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .content(createBody(overBound))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(1))).andExpect(jsonPath("$.errors[0].pointer").value("#/code"))
                .andExpect(jsonPath("$.errors[0].detail").value("Group Code must not exceed 50 characters"));

        // ...and exactly at the bound is accepted, so the bound is 50 and not something tighter
        mockMvc.perform(
                post(GROUPS_PATH).headers(headers).contentType(MediaType.APPLICATION_JSON).content(createBody(atBound)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.code").value(atBound));
    }

    @Test
    @DisplayName("POST returns 400 with the code-required key when the Group Code is nothing but a no-break space")
    void createGroup_returns400_whenTheCodeIsOnlyANoBreakSpace() throws Exception {
        // U+00A0 passes @NotBlank, so this reaches the service's own normalisation - the branch that keeps a code
        // led by a no-break space from landing beside an existing one under the same visible code.
        mockMvc.perform(post(GROUPS_PATH).headers(englishSysadminHeaders()).contentType(MediaType.APPLICATION_JSON)
                .content(createBody(NO_BREAK_SPACE))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Group Code is required"))
                .andExpect(jsonPath("$.messageKey").value("validation.multisourcing.group.code.required"));
    }

    // ========================================================================
    // Fixtures
    // ========================================================================

    /**
     * Deletes children before parents: group rows, then compositions, then raw materials, then the substances, INCI
     * names and companies this method created.
     */
    private void deleteFixtures() {
        identityRepository.deleteAll();
        memberRepository.deleteAll();
        groupRepository.deleteAll();
        ingredientCompositionRepository.deleteAll();
        compositionRepository.deleteAll();
        manufacturerRepository.deleteAll();
        rawMaterialRepository.deleteAll();
        substanceRepository.deleteAllById(createdSubstanceIds);
        inciRepository.deleteAllById(createdInciIds);
        companyRepository.deleteAllById(createdCompanyIds);
    }

    private HttpHeaders englishSysadminHeaders() {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", "en");
        return headers;
    }

    /**
     * The id of the only group in the database. {@code setUp} clears the table, so after a single successful create
     * this is that group — which avoids parsing the response body for an id the next request needs.
     */
    private UUID soleGroupId() {
        return groupRepository.findAll().stream().findFirst().orElseThrow().getId();
    }

    private UUID newSubstance() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        Inci euName = inciRepository.save(Inci.builder().name("MSG-EU-" + unique).build());
        Inci usName = inciRepository.save(Inci.builder().name("MSG-US-" + unique).build());
        createdInciIds.add(euName.getId());
        createdInciIds.add(usName.getId());
        UUID substanceId = substanceRepository.save(Substance.builder().euName(euName).usName(usName).build()).getId();
        createdSubstanceIds.add(substanceId);
        return substanceId;
    }

    /** A raw material with a manufacturer assignment row and no composition at all. */
    private UUID newRawMaterialWithManufacturerOnly() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        UUID id = rawMaterialRepository.save(RawMaterial.builder().commercialName("MSG material " + unique).build())
                .getId();
        Company manufacturer = companyRepository.save(Company.builder().name("MSG Manufacturer " + unique).build());
        createdCompanyIds.add(manufacturer.getId());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(id)
                .manufacturerCompanyId(manufacturer.getId()).build());
        return id;
    }

    /** A raw material satisfying both preconditions, carrying one substance at the given percentage. */
    private UUID newGroupableRawMaterial(UUID substanceId, BigDecimal percentage) {
        UUID id = newRawMaterialWithManufacturerOnly();
        addIngredient(newActiveComposition(id), substanceId, percentage);
        return id;
    }

    private RawMaterialComposition newActiveComposition(UUID ownerId) {
        return compositionRepository
                .save(RawMaterialComposition.builder().rawMaterial(rawMaterialRepository.getReferenceById(ownerId))
                        .versionNumber(1).effectiveDate(LocalDate.now()).versionComment("MP-701 fixture")
                        .status(CompositionStatus.ACTIVE).build());
    }

    private void addIngredient(RawMaterialComposition composition, UUID substanceId, BigDecimal percentage) {
        ingredientCompositionRepository.save(IngredientComposition.builder().composition(composition)
                .substance(substanceRepository.getReferenceById(substanceId)).percentageUsed(percentage).build());
    }

    /**
     * A create body for the fixture raw material, with the given Group Code.
     */
    private String createBody(String code) {
        return createBodyFor(rawMaterialId, code);
    }

    /**
     * A create body naming an arbitrary raw material, with the given Group Code.
     */
    private String createBodyFor(UUID ownerId, String code) {
        return """
                {
                    "rawMaterialId": "%s",
                    "code": "%s",
                    "name": "Glycerin 99.5%%",
                    "comment": null
                }
                """.formatted(ownerId, code);
    }

    private String joinBody(UUID groupId) {
        return """
                {
                    "groupId": "%s"
                }
                """.formatted(groupId);
    }
}
