package com.genericsoftware.regplatform.core.controller.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Action;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ActionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller integration tests for the MP-724 admin reference data - {@code /v1/reference-data/equipment-types},
 * {@code /v1/reference-data/actions} and {@code /v1/reference-data/equipment} - against real Keycloak authentication
 * and a real PostgreSQL database.
 *
 * <p>
 * Covers the authenticated happy paths and audit fields, the 401 for an unauthenticated caller, the validation, 404,
 * 409 and inactive-type refusals as RFC 7807 ProblemDetails with exact title, detail and status, and the same refusals
 * in French. The principal is always a real Keycloak token: nothing here mocks a user or disables security.
 *
 * <p>
 * Concrete implementation: {@code EquipmentReferenceDataControllerPostgresIT}. Needs Docker, so it runs on CI.
 *
 * @since 1.0
 */
@DisplayName("MP-724 equipment reference data - controller integration")
public abstract class EquipmentReferenceDataControllerAbstractIT {

    private static final String TYPES = "/v1/reference-data/equipment-types";
    private static final String ACTIONS = "/v1/reference-data/actions";
    private static final String EQUIPMENT = "/v1/reference-data/equipment";
    private static final String SITES = "/v1/reference-data/shared/sites";
    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final int MAX_NAME_LENGTH = 255;
    private static final int MAX_DESCRIPTION_LENGTH = 2000;
    private static final String DESCRIPTION_TOO_LONG = "Equipment description must not exceed 2000 characters";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KeycloakAuthHelper authHelper;

    @Autowired
    private EquipmentTypeRepository typeRepository;

    @Autowired
    private ActionRepository actionRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private SiteReferenceDataRepository siteRepository;

    private final List<UUID> createdSiteIds = new ArrayList<>();
    private Site lyon;
    private Site orleans;

    @BeforeEach
    void setUp() {
        clearTables();
        lyon = newSite("Lyon Plant");
        orleans = newSite("Orleans Plant");
    }

    /** Not transactional: every row is committed, so each method clears what it wrote. */
    @AfterEach
    void tearDown() {
        clearTables();
        siteRepository.deleteAllById(createdSiteIds);
        createdSiteIds.clear();
    }

    // ========================================================================
    // Authentication
    // ========================================================================

    @Test
    @DisplayName("every route - list, get, create, update and delete, and the site delete - answers 401 when unauthenticated")
    void routes_return401_whenNotAuthenticated() throws Exception {
        for (String path : List.of(TYPES, ACTIONS, EQUIPMENT)) {
            mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
            mockMvc.perform(get(path + "/{id}", UNKNOWN_ID)).andExpect(status().isUnauthorized());
            mockMvc.perform(post(path).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(
                    put(path + "/{id}", UNKNOWN_ID).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(delete(path + "/{id}", UNKNOWN_ID).with(csrf())).andExpect(status().isUnauthorized());
        }
        mockMvc.perform(delete(SITES + "/{id}", UNKNOWN_ID).with(csrf())).andExpect(status().isUnauthorized());
    }

    // ========================================================================
    // Equipment types
    // ========================================================================

    @Test
    @DisplayName("POST equipment type returns 201 with Location, active by default and populated audit fields")
    void createType_returns201WithLocationAndAuditFields() throws Exception {
        mockMvc.perform(post(TYPES).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"  Mixer \"}")).andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(TYPES + "/")))
                .andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.name").value("Mixer"))
                .andExpect(jsonPath("$.active").value(true)).andExpect(jsonPath("$.createdDate").exists())
                .andExpect(jsonPath("$.createdBy").value("sysadmin"));
    }

    @Test
    @DisplayName("POST equipment type returns 400 with the #/name pointer when the name is blank")
    void createType_returns400_whenNameIsBlank() throws Exception {
        mockMvc.perform(post(TYPES).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"   \"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Validation failed for one or more fields"))
                .andExpect(jsonPath("$.errors", hasSize(1))).andExpect(jsonPath("$.errors[0].pointer").value("#/name"))
                .andExpect(jsonPath("$.errors[0].detail").value("Equipment type name is required"));
    }

    @Test
    @DisplayName("POST equipment type accepts a 255-character name and refuses 256 characters")
    void createType_enforcesTheNameLengthBoundary() throws Exception {
        mockMvc.perform(post(TYPES).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + "a".repeat(MAX_NAME_LENGTH) + "\"}")).andExpect(status().isCreated());

        mockMvc.perform(post(TYPES).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + "b".repeat(MAX_NAME_LENGTH + 1) + "\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].pointer").value("#/name"))
                .andExpect(jsonPath("$.errors[0].detail").value("Equipment type name must not exceed 255 characters"));
    }

    @Test
    @DisplayName("POST equipment type returns 400 when the name is only no-break spaces, which @NotBlank lets through")
    void createType_returns400_whenNameIsOnlyNoBreakSpaces() throws Exception {
        String noBreakSpaces = String.valueOf((char) 0x00A0).repeat(3);

        mockMvc.perform(post(TYPES).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + noBreakSpaces + "\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Equipment type name is required"));
    }

    @Test
    @DisplayName("POST equipment type returns 409 Duplicate Resource when the name exists in another letter case")
    void createType_returns409InEnglish_whenNameExistsInOtherCase() throws Exception {
        newType("Mixer", true);

        mockMvc.perform(post(TYPES).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"mixer\"}")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource")).andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Equipment type 'mixer' already exists"))
                .andExpect(jsonPath("$.messageKey").value("exception.equipment.type.name.already.exists"));
    }

    @Test
    @DisplayName("POST equipment type returns the French duplicate message for a French caller")
    void createType_returns409InFrench_whenNameExists() throws Exception {
        newType("Mixer", true);

        mockMvc.perform(post(TYPES).with(csrf()).headers(french()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"MIXER\"}")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Un type d'équipement nommé 'MIXER' existe déjà"))
                .andExpect(jsonPath("$.messageKey").value("exception.equipment.type.name.already.exists"));
    }

    @Test
    @DisplayName("GET equipment type returns 404 Resource Not Found, in English and in French")
    void getType_returns404_whenUnknown() throws Exception {
        mockMvc.perform(get(TYPES + "/{id}", UNKNOWN_ID).headers(english())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Equipment type with ID '00000000-0000-0000-0000-000000000000' not found"))
                .andExpect(jsonPath("$.messageKey").value("exception.equipment.type.not.found.by.id"));

        mockMvc.perform(get(TYPES + "/{id}", UNKNOWN_ID).headers(french())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Type d'équipement avec l'ID '00000000-0000-0000-0000-000000000000' introuvable"));
    }

    /**
     * The empty-page response shape only. clearTables() empties the tables before each test, so this cannot see seed
     * rows and is not the AC7 check; {@code EquipmentReferenceDataMigrationSqlTest.migration_seedsNoRows} is.
     */
    @Test
    @DisplayName("GET equipment types returns an empty page when no type exists")
    void listTypes_returnsEmptyPage_whenNothingExists() throws Exception {
        mockMvc.perform(get(TYPES).headers(english())).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0))).andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    @DisplayName("GET equipment types paginates, sorts by name and filters by search; the last page is short")
    void listTypes_paginatesAndSearches() throws Exception {
        newType("Balance", true);
        newType("Mixer", true);
        newType("Tank", false);

        mockMvc.perform(get(TYPES).headers(english()).param("page", "0").param("size", "2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2))).andExpect(jsonPath("$.content[0].name").value("Balance"))
                .andExpect(jsonPath("$.content[1].name").value("Mixer"))
                .andExpect(jsonPath("$.page.totalElements").value(3));
        mockMvc.perform(get(TYPES).headers(english()).param("page", "1").param("size", "2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1))).andExpect(jsonPath("$.content[0].name").value("Tank"))
                .andExpect(jsonPath("$.content[0].active").value(false));
        mockMvc.perform(get(TYPES).headers(english()).param("search", "MIX")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1))).andExpect(jsonPath("$.content[0].name").value("Mixer"));
    }

    @Test
    @DisplayName("PUT equipment type changes only what is sent, and a JSON null leaves the field untouched")
    void updateType_changesOnlySentFields_andNullDoesNotClear() throws Exception {
        UUID id = newType("Mixer", true).getId();

        mockMvc.perform(put(TYPES + "/{id}", id).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": null, \"active\": false}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mixer")).andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.modifiedBy").value("sysadmin")).andExpect(jsonPath("$.modifiedDate").exists());
    }

    @Test
    @DisplayName("PUT equipment type returns 409 when renamed onto another type's name in another letter case")
    void updateType_returns409_whenRenamedOntoAnotherType() throws Exception {
        newType("Mixer", true);
        UUID tank = newType("Tank", true).getId();

        mockMvc.perform(put(TYPES + "/{id}", tank).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"MIXER\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.detail").value("Equipment type 'MIXER' already exists"));
    }

    @Test
    @DisplayName("DELETE equipment type returns 204 when unused and 404 when unknown")
    void deleteType_returns204OrNotFound() throws Exception {
        UUID id = newType("Mixer", true).getId();

        mockMvc.perform(delete(TYPES + "/{id}", id).with(csrf()).headers(english())).andExpect(status().isNoContent());
        mockMvc.perform(delete(TYPES + "/{id}", id).with(csrf()).headers(english())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("DELETE equipment type returns 409 naming the type when equipment uses it, in both locales")
    void deleteType_returns409_whenEquipmentUsesIt() throws Exception {
        EquipmentType tank = newType("Tank", true);
        newEquipment("Tank 1", tank, lyon);

        mockMvc.perform(delete(TYPES + "/{id}", tank.getId()).with(csrf()).headers(english()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(
                        "Equipment type 'Tank' is used by one or more pieces of equipment and cannot be deleted"))
                .andExpect(jsonPath("$.messageKey").value("exception.equipment.type.in.use"));
        mockMvc.perform(delete(TYPES + "/{id}", tank.getId()).with(csrf()).headers(french()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(
                        "Le type d'équipement 'Tank' est utilisé par un ou plusieurs équipements et ne peut pas être supprimé"));
        mockMvc.perform(get(TYPES + "/{id}", tank.getId()).headers(english())).andExpect(status().isOk());
    }

    // ========================================================================
    // Actions
    // ========================================================================

    @Test
    @DisplayName("POST action returns 201, then 409 for a case-different twin, in English and French")
    void createAction_returns201ThenDuplicateConflict() throws Exception {
        mockMvc.perform(post(ACTIONS).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Weigh\", \"active\": true}")).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.name").value("Weigh"))
                .andExpect(jsonPath("$.active").value(true)).andExpect(jsonPath("$.createdBy").value("sysadmin"));

        mockMvc.perform(post(ACTIONS).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"weigh\"}")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource")).andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Action 'weigh' already exists"))
                .andExpect(jsonPath("$.messageKey").value("exception.action.name.already.exists"));
        mockMvc.perform(post(ACTIONS).with(csrf()).headers(french()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"weigh\"}")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Une action nommée 'weigh' existe déjà"));
    }

    @Test
    @DisplayName("POST action returns 400 with the #/name pointer when the name is missing")
    void createAction_returns400_whenNameIsMissing() throws Exception {
        mockMvc.perform(
                post(ACTIONS).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].pointer").value("#/name"))
                .andExpect(jsonPath("$.errors[0].detail").value("Action name is required"));
    }

    @Test
    @DisplayName("GET, PUT and DELETE action: found, updated, listed with search, deleted, then 404")
    void actionLifecycle_readUpdateSearchDelete() throws Exception {
        UUID id = newAction("Weigh", true).getId();
        newAction("Heat", true);

        mockMvc.perform(get(ACTIONS + "/{id}", id).headers(english())).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Weigh"));
        mockMvc.perform(put(ACTIONS + "/{id}", id).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Weigh out\", \"active\": false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Weigh out"))
                .andExpect(jsonPath("$.active").value(false)).andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
        mockMvc.perform(get(ACTIONS).headers(english()).param("search", "weigh")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(id.toString()));
        mockMvc.perform(delete(ACTIONS + "/{id}", id).with(csrf()).headers(english()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(ACTIONS + "/{id}", id).headers(english())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Action with ID '" + id + "' not found"));
    }

    // ========================================================================
    // Equipment
    // ========================================================================

    @Test
    @DisplayName("POST equipment returns 201 with Location, resolved type and site names, description and audit fields")
    void createEquipment_returns201WithResolvedNamesAndAuditFields() throws Exception {
        EquipmentType tank = newType("Tank", true);

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 1", "Stainless, 500 L", tank.getId(), lyon.getId())))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Tank 1"))
                .andExpect(jsonPath("$.description").value("Stainless, 500 L"))
                .andExpect(jsonPath("$.equipmentTypeId").value(tank.getId().toString()))
                .andExpect(jsonPath("$.equipmentTypeName").value("Tank"))
                .andExpect(jsonPath("$.siteId").value(lyon.getId().toString()))
                .andExpect(jsonPath("$.siteName").value("Lyon Plant")).andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdDate").exists()).andExpect(jsonPath("$.createdBy").value("sysadmin"));
    }

    @Test
    @DisplayName("POST equipment returns 400 naming each missing required field")
    void createEquipment_returns400_whenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\": \"orphan\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed")).andExpect(jsonPath("$.errors", hasSize(3)))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/name')].detail").value("Equipment name is required"))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/equipmentTypeId')].detail")
                        .value("Equipment type is required"))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/siteId')].detail").value("Site is required"));
    }

    @Test
    @DisplayName("POST equipment returns the French validation messages for a French caller")
    void createEquipment_returns400InFrench_whenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(french()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\": \"orphan\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.errors", hasSize(3)))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/name')].detail")
                        .value("Le nom de l'équipement est obligatoire"))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/equipmentTypeId')].detail")
                        .value("Le type d'équipement est obligatoire"))
                .andExpect(jsonPath("$.errors[?(@.pointer=='#/siteId')].detail").value("Le site est obligatoire"));
    }

    @Test
    @DisplayName("POST and PUT equipment accept a 2000-character description and refuse 2001, in both locales")
    void equipment_enforcesTheDescriptionLengthBoundary() throws Exception {
        EquipmentType tank = newType("Tank", true);
        UUID id = newEquipment("Tank 1", tank, lyon).getId();

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 2", "a".repeat(MAX_DESCRIPTION_LENGTH), tank.getId(), lyon.getId())))
                .andExpect(status().isCreated());

        String tooLong = "b".repeat(MAX_DESCRIPTION_LENGTH + 1);
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 3", tooLong, tank.getId(), lyon.getId())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].pointer").value("#/description"))
                .andExpect(jsonPath("$.errors[0].detail").value(DESCRIPTION_TOO_LONG));
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(french()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 3", tooLong, tank.getId(), lyon.getId())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].detail")
                        .value("La description de l'équipement ne doit pas dépasser 2000 caractères"));
        mockMvc.perform(put(EQUIPMENT + "/{id}", id).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"description\": \"" + tooLong + "\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].detail").value(DESCRIPTION_TOO_LONG));
    }

    @Test
    @DisplayName("POST equipment returns 404 for an unknown type and for an unknown site")
    void createEquipment_returns404_whenTypeOrSiteUnknown() throws Exception {
        EquipmentType tank = newType("Tank", true);

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 1", null, UNKNOWN_ID, lyon.getId()))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Equipment type with ID '00000000-0000-0000-0000-000000000000' not found"));
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 1", null, tank.getId(), UNKNOWN_ID))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("Site with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("POST equipment accepts the same name on two sites and returns 409 naming the site on the same site")
    void createEquipment_isUniquePerSite() throws Exception {
        EquipmentType tank = newType("Tank", true);
        newEquipment("Tank 1", tank, lyon);

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 1", null, tank.getId(), orleans.getId()))).andExpect(status().isCreated())
                .andExpect(jsonPath("$.siteName").value("Orleans Plant"));

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("tank 1", null, tank.getId(), lyon.getId()))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource")).andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Equipment 'tank 1' already exists on site 'Lyon Plant'"))
                .andExpect(jsonPath("$.messageKey").value("exception.equipment.name.already.exists.on.site"));
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(french()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("tank 1", null, tank.getId(), lyon.getId()))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Un équipement nommé 'tank 1' existe déjà sur le site 'Lyon Plant'"));
    }

    @Test
    @DisplayName("POST equipment returns 400 when the chosen type is inactive, in both locales")
    void createEquipment_returns400_whenTypeIsInactive() throws Exception {
        EquipmentType retired = newType("Mixer", false);

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Mixer 1", null, retired.getId(), lyon.getId())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Reference data 'Mixer' is inactive and cannot be used."))
                .andExpect(jsonPath("$.messageKey").value("exception.reference.data.inactive"));
        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(french()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Mixer 1", null, retired.getId(), lyon.getId())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail")
                        .value("La donnée de référence 'Mixer' est inactive et ne peut pas être utilisée."));
    }

    @Test
    @DisplayName("POST equipment returns 400 when the chosen site is inactive; PUT refuses a change to one but keeps the current")
    void equipment_appliesTheInactiveSiteRule() throws Exception {
        EquipmentType tank = newType("Tank", true);
        Site closed = newSite("Closed Plant", false);
        UUID id = newEquipment("Tank 1", tank, lyon).getId();

        mockMvc.perform(post(EQUIPMENT).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                .content(equipmentBody("Tank 2", null, tank.getId(), closed.getId())))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Reference data 'Closed Plant' is inactive and cannot be used."))
                .andExpect(jsonPath("$.messageKey").value("exception.reference.data.inactive"));
        mockMvc.perform(put(EQUIPMENT + "/{id}", id).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"siteId\": \"" + closed.getId() + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messageKey").value("exception.reference.data.inactive"));

        lyon.setActive(false);
        siteRepository.save(lyon);
        mockMvc.perform(
                put(EQUIPMENT + "/{id}", id).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"siteId\": \"" + lyon.getId() + "\", \"description\": \"edited\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.siteName").value("Lyon Plant"))
                .andExpect(jsonPath("$.description").value("edited"));
    }

    @Test
    @DisplayName("PUT equipment refuses a change to an inactive type but keeps a type that was deactivated later")
    void updateEquipment_appliesTheInactiveTypeRuleOnlyOnChange() throws Exception {
        EquipmentType tank = newType("Tank", true);
        EquipmentType retired = newType("Mixer", false);
        UUID id = newEquipment("Tank 1", tank, lyon).getId();

        mockMvc.perform(put(EQUIPMENT + "/{id}", id).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentTypeId\": \"" + retired.getId() + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Reference data 'Mixer' is inactive and cannot be used."));

        tank.setActive(false);
        typeRepository.save(tank);
        mockMvc.perform(
                put(EQUIPMENT + "/{id}", id).with(csrf()).headers(english()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentTypeId\": \"" + tank.getId() + "\", \"description\": \"edited\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.equipmentTypeName").value("Tank"))
                .andExpect(jsonPath("$.description").value("edited"))
                .andExpect(jsonPath("$.modifiedBy").value("sysadmin"));
    }

    @Test
    @DisplayName("PUT equipment clears the description with a blank string, and returns 409 when moved onto a taken name")
    void updateEquipment_clearsDescriptionAndChecksTheTargetSite() throws Exception {
        EquipmentType tank = newType("Tank", true);
        UUID onLyon = newEquipment("Tank 1", tank, lyon).getId();
        newEquipment("Tank 1", tank, orleans);

        mockMvc.perform(put(EQUIPMENT + "/{id}", onLyon).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"description\": \"  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value(nullValue()));

        mockMvc.perform(put(EQUIPMENT + "/{id}", onLyon).with(csrf()).headers(english())
                .contentType(MediaType.APPLICATION_JSON).content("{\"siteId\": \"" + orleans.getId() + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Equipment 'Tank 1' already exists on site 'Orleans Plant'"));
    }

    @Test
    @DisplayName("GET equipment lists rows with type and site names, searches by any of them and returns 404 for an unknown id")
    void getEquipment_listsSearchesAndReturns404() throws Exception {
        EquipmentType tank = newType("Tank", true);
        EquipmentType balance = newType("Balance", true);
        newEquipment("Tank 1", tank, lyon);
        UUID scaleId = newEquipment("Scale A", balance, orleans).getId();

        mockMvc.perform(get(EQUIPMENT).headers(english()).param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1))).andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(2));
        mockMvc.perform(get(EQUIPMENT).headers(english()).param("search", "orleans")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1))).andExpect(jsonPath("$.content[0].name").value("Scale A"))
                .andExpect(jsonPath("$.content[0].equipmentTypeName").value("Balance"))
                .andExpect(jsonPath("$.content[0].siteName").value("Orleans Plant"));
        mockMvc.perform(get(EQUIPMENT).headers(english()).param("search", "no-match")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get(EQUIPMENT + "/{id}", scaleId).headers(english())).andExpect(status().isOk())
                .andExpect(jsonPath("$.siteName").value("Orleans Plant"));
        mockMvc.perform(get(EQUIPMENT + "/{id}", UNKNOWN_ID).headers(english())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found")).andExpect(jsonPath("$.detail")
                        .value("Equipment with ID '00000000-0000-0000-0000-000000000000' not found"));
    }

    @Test
    @DisplayName("DELETE equipment returns 204 and then 404")
    void deleteEquipment_returns204ThenNotFound() throws Exception {
        UUID id = newEquipment("Tank 1", newType("Tank", true), lyon).getId();

        mockMvc.perform(delete(EQUIPMENT + "/{id}", id).with(csrf()).headers(english()))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(EQUIPMENT + "/{id}", id).with(csrf()).headers(english()))
                .andExpect(status().isNotFound());
    }

    // ========================================================================
    // Deleting a site that has equipment
    // ========================================================================

    @Test
    @DisplayName("DELETE site returns 409 naming the site when it has equipment, in both locales, and 204 once it has none")
    void deleteSite_returns409_whenItHasEquipment() throws Exception {
        UUID equipmentId = newEquipment("Tank 1", newType("Tank", true), lyon).getId();

        mockMvc.perform(delete(SITES + "/{id}", lyon.getId()).with(csrf()).headers(english()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Duplicate Resource"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Site 'Lyon Plant' has equipment and cannot be deleted"))
                .andExpect(jsonPath("$.messageKey").value("exception.site.in.use.by.equipment"));
        mockMvc.perform(delete(SITES + "/{id}", lyon.getId()).with(csrf()).headers(french()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail")
                        .value("Le site 'Lyon Plant' possède des équipements et ne peut pas être supprimé"));

        mockMvc.perform(delete(EQUIPMENT + "/{id}", equipmentId).with(csrf()).headers(english()))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(SITES + "/{id}", lyon.getId()).with(csrf()).headers(english()))
                .andExpect(status().isNoContent());
    }

    // ========================================================================
    // Helpers
    // ========================================================================

    private HttpHeaders english() {
        return localised("en");
    }

    private HttpHeaders french() {
        return localised("fr");
    }

    private HttpHeaders localised(String language) {
        HttpHeaders headers = authHelper.sysadminHeaders();
        headers.set("Accept-Language", language);
        return headers;
    }

    private void clearTables() {
        equipmentRepository.deleteAll();
        typeRepository.deleteAll();
        actionRepository.deleteAll();
    }

    private Site newSite(String name) {
        return newSite(name, true);
    }

    private Site newSite(String name, boolean active) {
        Site site = siteRepository.save(Site.builder().code("MP724-" + UUID.randomUUID().toString().substring(0, 8))
                .name(name).active(active).build());
        createdSiteIds.add(site.getId());
        return site;
    }

    private EquipmentType newType(String name, boolean active) {
        return typeRepository.save(EquipmentType.builder().name(name).active(active).build());
    }

    private Action newAction(String name, boolean active) {
        return actionRepository.save(Action.builder().name(name).active(active).build());
    }

    private Equipment newEquipment(String name, EquipmentType type, Site site) {
        return equipmentRepository.save(Equipment.builder().name(name).equipmentType(type).site(site).build());
    }

    private static String equipmentBody(String name, String description, UUID typeId, UUID siteId) {
        String descriptionJson = description == null ? "null" : "\"" + description + "\"";
        return """
                {
                    "name": "%s",
                    "description": %s,
                    "equipmentTypeId": "%s",
                    "siteId": "%s"
                }
                """.formatted(name, descriptionJson, typeId, siteId);
    }
}
