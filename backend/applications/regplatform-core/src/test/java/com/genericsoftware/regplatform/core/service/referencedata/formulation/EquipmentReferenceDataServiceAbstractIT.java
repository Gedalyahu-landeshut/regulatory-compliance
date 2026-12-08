package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.ActionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateActionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateActionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.specification.EquipmentSpecification;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.SiteService;
import com.genericsoftware.regplatform.core.util.ConstraintViolations;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Service-level integration tests for the MP-724 reference data - equipment types, actions and equipment - against a
 * real database. Nothing is mocked: real services, repositories, auditing and a rolled-back transaction per test.
 *
 * <p>
 * Concrete implementations: {@code EquipmentReferenceDataServiceH2IT} (H2) and
 * {@code EquipmentReferenceDataServicePostgresIT} (PostgreSQL Testcontainer). All logic lives here.
 *
 * <p>
 * Both harnesses build their schema from the entities with Flyway disabled, so these tests prove the mapping, the
 * queries (including the fetch of the list's two associations) and the service rules - not the migration.
 *
 * @since 1.0
 */
@DisplayName("MP-724 equipment reference data - service integration")
@Transactional
@WithMockUser(username = "sysadmin")
public abstract class EquipmentReferenceDataServiceAbstractIT {

    private static final Pageable FIRST_PAGE_OF_TWO = PageRequest.of(0, 2, Sort.by("name"));

    @Autowired
    protected EquipmentTypeService typeService;

    @Autowired
    protected ActionService actionService;

    @Autowired
    protected EquipmentService equipmentService;

    @Autowired
    protected SiteService siteService;

    @Autowired
    protected EquipmentRepository equipmentRepository;

    @Autowired
    protected SiteReferenceDataRepository siteRepository;

    @Autowired
    protected EntityManager entityManager;

    @Autowired
    protected Environment environment;

    private Site lyon;
    private Site orleans;
    private EquipmentTypeResponse tank;

    @BeforeEach
    void setUp() {
        lyon = siteRepository.save(Site.builder().code(unique("LYO")).name("Lyon " + unique("Plant")).build());
        orleans = siteRepository.save(Site.builder().code(unique("ORL")).name("Orleans " + unique("Plant")).build());
        tank = typeService.create(new CreateEquipmentTypeRequest(unique("Tank"), true));
    }

    // ==================== equipment types ====================

    @Test
    @DisplayName("an equipment type is created active with audit fields, and read back")
    void createType_persistsActiveTypeWithAuditFields_when_nameIsFree() {
        EquipmentTypeResponse created =
                typeService.create(new CreateEquipmentTypeRequest("  Mixer-" + unique("") + " ", null));

        EquipmentTypeResponse found = typeService.findById(created.id());
        assertThat(found.name()).startsWith("Mixer-").doesNotEndWith(" ");
        assertThat(found.active()).isTrue();
        assertThat(found.createdBy()).isEqualTo("sysadmin");
        assertThat(found.createdDate()).isNotNull();
    }

    @Test
    @DisplayName("a type whose name differs only by case from an existing one is refused")
    void createType_throwsDuplicate_when_nameDiffersOnlyByCase() {
        String name = unique("Balance");
        typeService.create(new CreateEquipmentTypeRequest(name, true));

        assertThatThrownBy(() -> typeService.create(new CreateEquipmentTypeRequest(name.toUpperCase(), true)))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("renaming a type onto another type's name is refused; changing only its letter case is allowed")
    void updateType_refusesOtherTypesNameButAllowsOwnCaseChange() {
        String other = unique("Scale");
        typeService.create(new CreateEquipmentTypeRequest(other, true));

        assertThatThrownBy(() -> typeService.update(tank.id(),
                new UpdateEquipmentTypeRequest(Optional.of(other.toLowerCase()), Optional.empty())))
                .isInstanceOf(DuplicateResourceException.class);

        EquipmentTypeResponse recased = typeService.update(tank.id(),
                new UpdateEquipmentTypeRequest(Optional.of(tank.name().toUpperCase()), Optional.empty()));
        assertThat(recased.name()).isEqualTo(tank.name().toUpperCase());
    }

    @Test
    @DisplayName("types are searched, paginated, and the last page is short")
    void findAllTypes_paginatesAndSearches() {
        typeService.create(new CreateEquipmentTypeRequest("Zeta-" + unique(""), true));
        typeService.create(new CreateEquipmentTypeRequest("Zulu-" + unique(""), true));

        Page<EquipmentTypeResponse> filtered = typeService.findAll(Optional.of("ZE"), FIRST_PAGE_OF_TWO);
        assertThat(filtered.getContent()).isNotEmpty().extracting(EquipmentTypeResponse::name)
                .allMatch(n -> n.startsWith("Zeta-"));

        Page<EquipmentTypeResponse> all = typeService.findAll(Optional.empty(), PageRequest.of(0, 1, Sort.by("name")));
        assertThat(all.getContent()).hasSize(1);
        assertThat(all.getTotalElements()).isGreaterThanOrEqualTo(3);

        Page<EquipmentTypeResponse> beyond =
                typeService.findAll(Optional.empty(), PageRequest.of((int) all.getTotalPages() + 1, 1));
        assertThat(beyond.getContent()).isEmpty();

        assertThat(typeService.findAll(Optional.of("no-such-type-" + unique("")), FIRST_PAGE_OF_TWO).getContent())
                .isEmpty();
    }

    @Test
    @DisplayName("a type used by equipment cannot be deleted; once the equipment is gone it can")
    void deleteType_isRefusedWhileInUse_thenAllowed() {
        EquipmentResponse tank1 =
                equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), lyon.getId(), true));

        assertThatThrownBy(() -> typeService.delete(tank.id())).isInstanceOfSatisfying(ResourceInUseException.class,
                ex -> assertThat(ex.getParameters()).containsExactly(tank.name()));

        equipmentService.delete(tank1.id());
        entityManager.flush();
        typeService.delete(tank.id());

        assertThatThrownBy(() -> typeService.findById(tank.id())).isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== actions ====================

    @Test
    @DisplayName("an action is created, renamed, searched, deactivated and deleted; a case-different twin is refused")
    void actionLifecycle_enforcesCaseInsensitiveUniqueness() {
        String name = unique("Weigh");
        ActionResponse weigh = actionService.create(new CreateActionRequest(name, true));
        assertThat(weigh.active()).isTrue();
        assertThat(weigh.createdBy()).isEqualTo("sysadmin");

        assertThatThrownBy(() -> actionService.create(new CreateActionRequest(name.toLowerCase(), true)))
                .isInstanceOf(DuplicateResourceException.class);

        ActionResponse heated = actionService.update(weigh.id(),
                new UpdateActionRequest(Optional.of("Heat-" + unique("")), Optional.of(false)));
        assertThat(heated.active()).isFalse();
        assertThat(actionService.findAll(Optional.of("heat-"), FIRST_PAGE_OF_TWO).getContent())
                .extracting(ActionResponse::id).contains(weigh.id());

        actionService.delete(weigh.id());
        assertThatThrownBy(() -> actionService.findById(weigh.id())).isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== equipment ====================

    @Test
    @DisplayName("equipment is created with its type and site names, description and audit fields")
    void createEquipment_returnsResolvedNamesAndAuditFields() {
        EquipmentResponse created = equipmentService
                .create(new CreateEquipmentRequest("Tank 1", "Stainless, 500 L", tank.id(), lyon.getId(), null));

        EquipmentResponse found = equipmentService.findById(created.id());
        assertThat(found.name()).isEqualTo("Tank 1");
        assertThat(found.description()).isEqualTo("Stainless, 500 L");
        assertThat(found.equipmentTypeId()).isEqualTo(tank.id());
        assertThat(found.equipmentTypeName()).isEqualTo(tank.name());
        assertThat(found.siteId()).isEqualTo(lyon.getId());
        assertThat(found.siteName()).isEqualTo(lyon.getName());
        assertThat(found.active()).isTrue();
        assertThat(found.createdBy()).isEqualTo("sysadmin");
    }

    @Test
    @DisplayName("the same name is accepted on two sites but refused twice on one site, in any letter case, naming the site")
    void createEquipment_isUniquePerSiteIgnoringCase() {
        equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), lyon.getId(), true));

        EquipmentResponse onOtherSite =
                equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), orleans.getId(), true));
        assertThat(onOtherSite.siteName()).isEqualTo(orleans.getName());

        assertThatThrownBy(() -> equipmentService
                .create(new CreateEquipmentRequest("TANK 1", null, tank.id(), lyon.getId(), true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.name.already.exists.on.site");
                    assertThat(ex.getParameters()).containsExactly("TANK 1", lyon.getName());
                });
    }

    @Test
    @DisplayName("an inactive type cannot be chosen on create or when the type changes, but an unchanged one stays allowed")
    void inactiveType_isRefusedOnCreateAndChange_butKeptWhenUnchanged() {
        EquipmentResponse tank1 =
                equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), lyon.getId(), true));
        EquipmentTypeResponse retired = typeService.create(new CreateEquipmentTypeRequest(unique("Retired"), false));

        assertThatThrownBy(() -> equipmentService
                .create(new CreateEquipmentRequest("Tank 2", null, retired.id(), lyon.getId(), true)))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(
                () -> equipmentService
                        .update(tank1.id(),
                                new UpdateEquipmentRequest(Optional.empty(), Optional.empty(),
                                        Optional.of(retired.id()), Optional.empty(), Optional.empty())))
                .isInstanceOf(BusinessRuleException.class);

        typeService.update(tank.id(), new UpdateEquipmentTypeRequest(Optional.empty(), Optional.of(false)));
        EquipmentResponse edited = equipmentService.update(tank1.id(), new UpdateEquipmentRequest(Optional.empty(),
                Optional.of("now described"), Optional.of(tank.id()), Optional.empty(), Optional.empty()));
        assertThat(edited.description()).isEqualTo("now described");
        assertThat(edited.equipmentTypeId()).isEqualTo(tank.id());
    }

    @Test
    @DisplayName("an inactive site cannot be chosen on create or when the site changes, but an unchanged one stays allowed")
    void inactiveSite_isRefusedOnCreateAndChange_butKeptWhenUnchanged() {
        EquipmentResponse tank1 =
                equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), lyon.getId(), true));
        Site closed =
                siteRepository.save(Site.builder().code(unique("CLO")).name(unique("Closed")).active(false).build());

        assertThatThrownBy(() -> equipmentService
                .create(new CreateEquipmentRequest("Tank 2", null, tank.id(), closed.getId(), true)))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(
                () -> equipmentService.update(tank1.id(),
                        new UpdateEquipmentRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                                Optional.of(closed.getId()), Optional.empty())))
                .isInstanceOf(BusinessRuleException.class);

        lyon.setActive(false);
        siteRepository.saveAndFlush(lyon);
        EquipmentResponse edited = equipmentService.update(tank1.id(), new UpdateEquipmentRequest(Optional.empty(),
                Optional.of("now described"), Optional.empty(), Optional.of(lyon.getId()), Optional.empty()));
        assertThat(edited.description()).isEqualTo("now described");
        assertThat(edited.siteId()).isEqualTo(lyon.getId());
    }

    @Test
    @DisplayName("moving equipment to a site that already holds its name is refused; to a free site it is moved")
    void updateEquipment_checksTheNameOnTheTargetSite() {
        EquipmentResponse onLyon =
                equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), lyon.getId(), true));
        equipmentService.create(new CreateEquipmentRequest("tank 1", null, tank.id(), orleans.getId(), true));

        UpdateEquipmentRequest moveToOrleans = new UpdateEquipmentRequest(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(orleans.getId()), Optional.empty());
        assertThatThrownBy(() -> equipmentService.update(onLyon.id(), moveToOrleans)).isInstanceOfSatisfying(
                DuplicateResourceException.class,
                ex -> assertThat(ex.getParameters()).containsExactly("Tank 1", orleans.getName()));

        EquipmentResponse renamedThenMoved =
                equipmentService.update(onLyon.id(), new UpdateEquipmentRequest(Optional.of("Tank 9"), Optional.empty(),
                        Optional.empty(), Optional.of(orleans.getId()), Optional.empty()));
        assertThat(renamedThenMoved.siteName()).isEqualTo(orleans.getName());
        assertThat(renamedThenMoved.name()).isEqualTo("Tank 9");
    }

    @Test
    @DisplayName("a blank description sent on update clears it")
    void updateEquipment_clearsDescription_when_blankSent() {
        EquipmentResponse created = equipmentService
                .create(new CreateEquipmentRequest("Tank 1", "to be cleared", tank.id(), lyon.getId(), true));

        EquipmentResponse cleared = equipmentService.update(created.id(), new UpdateEquipmentRequest(Optional.empty(),
                Optional.of("   "), Optional.empty(), Optional.empty(), Optional.empty()));

        assertThat(cleared.description()).isNull();
    }

    @Test
    @DisplayName("the list searches equipment, type and site names as literal text and pages correctly")
    void findAllEquipment_searchesNamesLiterallyAndPages() {
        equipmentService.create(new CreateEquipmentRequest("Alpha", null, tank.id(), lyon.getId(), true));
        equipmentService.create(new CreateEquipmentRequest("100%_Beta", null, tank.id(), lyon.getId(), true));
        equipmentService.create(new CreateEquipmentRequest("Gamma", null, tank.id(), orleans.getId(), true));

        assertThat(search("alph")).extracting(EquipmentResponse::name).containsExactly("Alpha");
        assertThat(search(tank.name().toLowerCase())).hasSize(3);
        assertThat(search(orleans.getName())).extracting(EquipmentResponse::name).containsExactly("Gamma");
        assertThat(search("%")).extracting(EquipmentResponse::name).containsExactly("100%_Beta");
        assertThat(search("_")).extracting(EquipmentResponse::name).containsExactly("100%_Beta");
        assertThat(search("nothing-matches-" + unique(""))).isEmpty();

        Page<EquipmentResponse> firstPage = equipmentService.findAll(Optional.empty(), FIRST_PAGE_OF_TWO);
        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalElements()).isEqualTo(3);
        Page<EquipmentResponse> lastPage =
                equipmentService.findAll(Optional.empty(), PageRequest.of(1, 2, Sort.by("name")));
        assertThat(lastPage.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("the list query fetches the type and the site with the page instead of one query per row")
    void listQuery_fetchesTypeAndSite_withoutPerRowQueries() {
        equipmentService.create(new CreateEquipmentRequest("Alpha", null, tank.id(), lyon.getId(), true));
        entityManager.flush();
        entityManager.clear();

        Page<Equipment> page =
                equipmentRepository.findAll(EquipmentSpecification.search(Optional.empty()), PageRequest.of(0, 20));

        var unitOfWork = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(page.getContent()).isNotEmpty().allSatisfy(row -> {
            assertThat(unitOfWork.isLoaded(row, "equipmentType")).isTrue();
            assertThat(unitOfWork.isLoaded(row, "site")).isTrue();
        });
    }

    // ==================== sites ====================

    @Test
    @DisplayName("a site that has equipment cannot be deleted, naming the site; one without equipment can")
    void deleteSite_isRefusedWhileItHasEquipment() {
        equipmentService.create(new CreateEquipmentRequest("Tank 1", null, tank.id(), lyon.getId(), true));

        assertThatThrownBy(() -> siteService.delete(lyon.getId())).isInstanceOfSatisfying(ResourceInUseException.class,
                ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.site.in.use.by.equipment");
                    assertThat(ex.getParameters()).containsExactly(lyon.getName());
                });

        siteService.delete(orleans.getId());
        entityManager.flush();
        assertThat(siteRepository.existsById(orleans.getId())).isFalse();
        assertThat(siteRepository.existsById(lyon.getId())).isTrue();
    }

    // ==================== the narrow constraint translation ====================

    @Test
    @DisplayName("PostgreSQL reports the unique constraint's name, so the race translation can fire")
    void uniqueViolation_isRecognisedByConstraintName() {
        // H2 does not report the violated constraint's name to Hibernate (it is null), so on H2 the narrow catch
        // simply lets the raw violation through; PostgreSQL is the engine that matters here.
        assumeTrue(environment.acceptsProfiles(Profiles.of("postgres")),
                "constraint names are reported by PostgreSQL only");
        EquipmentType type = entityManager.find(EquipmentType.class, tank.id());
        equipmentRepository.saveAndFlush(Equipment.builder().name("Tank 1").equipmentType(type).site(lyon).build());

        DataIntegrityViolationException violation = org.junit.jupiter.api.Assertions
                .assertThrows(DataIntegrityViolationException.class, () -> equipmentRepository
                        .saveAndFlush(Equipment.builder().name("Tank 1").equipmentType(type).site(lyon).build()));

        assertThat(ConstraintViolations.isViolationOf(violation, EquipmentService.SITE_NAME_UNIQUE_CONSTRAINT))
                .isTrue();
        assertThat(ConstraintViolations.isViolationOf(violation, "fk_equipment_site")).isFalse();
    }

    private java.util.List<EquipmentResponse> search(String term) {
        return equipmentService.findAll(Optional.of(term), PageRequest.of(0, 20, Sort.by("name"))).getContent();
    }

    private static String unique(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8);
    }
}
