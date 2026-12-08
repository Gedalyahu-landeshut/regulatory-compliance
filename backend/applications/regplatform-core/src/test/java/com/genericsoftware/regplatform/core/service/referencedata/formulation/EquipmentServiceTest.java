package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EquipmentService Unit Tests")
class EquipmentServiceTest {

    private static final String NO_BREAK_SPACE = String.valueOf((char) 0x00A0);

    @Mock
    private EquipmentRepository repository;

    @Mock
    private EquipmentTypeRepository equipmentTypeRepository;

    @Mock
    private SiteReferenceDataRepository siteRepository;

    @InjectMocks
    private EquipmentService service;

    private EquipmentType tank;
    private EquipmentType inactiveMixer;
    private Site lyon;
    private Site orleans;
    private Site inactiveSite;
    private Equipment equipment;
    private UUID id;

    @BeforeEach
    void setUp() {
        tank = EquipmentType.builder().id(UUID.randomUUID()).name("Tank").active(true).build();
        inactiveMixer = EquipmentType.builder().id(UUID.randomUUID()).name("Mixer").active(false).build();
        lyon = Site.builder().id(UUID.randomUUID()).code("LYO").name("Lyon Plant").build();
        orleans = Site.builder().id(UUID.randomUUID()).code("ORL").name("Orleans Plant").build();
        inactiveSite = Site.builder().id(UUID.randomUUID()).code("CLO").name("Closed Plant").active(false).build();
        id = UUID.randomUUID();
        equipment = Equipment.builder().id(id).name("Tank 1").description("500 L").equipmentType(tank).site(lyon)
                .active(true).build();
    }

    // ==================== create ====================

    @Test
    @DisplayName("create saves trimmed equipment with a null description when it is blank, and names type and site")
    void create_savesTrimmedEquipment_when_requestIsValid() {
        stubTypeAndSite(tank, lyon);
        when(repository.existsByNameIgnoreCaseAndSiteId("Tank 1", lyon.getId())).thenReturn(false);
        when(repository.saveAndFlush(any(Equipment.class))).thenAnswer(call -> call.getArgument(0));

        EquipmentResponse response = service.create(
                new CreateEquipmentRequest(NO_BREAK_SPACE + " Tank 1 ", "   ", tank.getId(), lyon.getId(), null));

        ArgumentCaptor<Equipment> saved = ArgumentCaptor.forClass(Equipment.class);
        verify(repository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Tank 1");
        assertThat(saved.getValue().getDescription()).isNull();
        assertThat(saved.getValue().getActive()).isTrue();
        assertThat(response.equipmentTypeName()).isEqualTo("Tank");
        assertThat(response.siteName()).isEqualTo("Lyon Plant");
        assertThat(response.equipmentTypeId()).isEqualTo(tank.getId());
        assertThat(response.siteId()).isEqualTo(lyon.getId());
    }

    @Test
    @DisplayName("create accepts the same name on a different site: the probe is scoped to the chosen site")
    void create_savesEquipment_when_sameNameExistsOnAnotherSite() {
        stubTypeAndSite(tank, orleans);
        when(repository.existsByNameIgnoreCaseAndSiteId("Tank 1", orleans.getId())).thenReturn(false);
        when(repository.saveAndFlush(any(Equipment.class))).thenAnswer(call -> call.getArgument(0));

        EquipmentResponse response =
                service.create(new CreateEquipmentRequest("Tank 1", null, tank.getId(), orleans.getId(), true));

        assertThat(response.siteName()).isEqualTo("Orleans Plant");
        verify(repository, never()).existsByNameIgnoreCaseAndSiteId(any(), eq(lyon.getId()));
    }

    @Test
    @DisplayName("create refuses a same-site duplicate in another letter case, naming the site")
    void create_throwsDuplicateNamingSite_when_sameSiteAndCaseDiffers() {
        stubTypeAndSite(tank, lyon);
        when(repository.existsByNameIgnoreCaseAndSiteId("tank 1", lyon.getId())).thenReturn(true);

        assertThatThrownBy(
                () -> service.create(new CreateEquipmentRequest("tank 1", null, tank.getId(), lyon.getId(), true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.name.already.exists.on.site");
                    assertThat(ex.getParameters()).containsExactly("tank 1", "Lyon Plant");
                });
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create refuses an inactive equipment type with the reference-data-inactive key")
    void create_throwsBusinessRule_when_typeIsInactive() {
        stubTypeAndSite(inactiveMixer, lyon);

        assertThatThrownBy(() -> service
                .create(new CreateEquipmentRequest("Mixer 1", null, inactiveMixer.getId(), lyon.getId(), true)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive");
                    assertThat(ex.getParameters()).containsExactly("Mixer");
                });
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create refuses an inactive site with the reference-data-inactive key naming the site")
    void create_throwsBusinessRule_when_siteIsInactive() {
        stubTypeAndSite(tank, inactiveSite);

        assertThatThrownBy(() -> service
                .create(new CreateEquipmentRequest("Tank 1", null, tank.getId(), inactiveSite.getId(), true)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive");
                    assertThat(ex.getParameters()).containsExactly("Closed Plant");
                });
        verify(repository, never()).existsByNameIgnoreCaseAndSiteId(any(), any());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException for an unknown equipment type")
    void create_throwsNotFound_when_typeUnknown() {
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(equipmentTypeRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> service.create(new CreateEquipmentRequest("Tank 1", null, unknown, lyon.getId(), true)))
                .isInstanceOfSatisfying(ResourceNotFoundException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.not.found.by.id");
                    assertThat(ex.getParameters()).containsExactly(unknown);
                });
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException for an unknown site")
    void create_throwsNotFound_when_siteUnknown() {
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(equipmentTypeRepository.findById(tank.getId())).thenReturn(Optional.of(tank));
        when(siteRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> service.create(new CreateEquipmentRequest("Tank 1", null, tank.getId(), unknown, true)))
                .isInstanceOfSatisfying(ResourceNotFoundException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.site.not.found.by.id"));
    }

    @Test
    @DisplayName("create refuses a name that is only no-break spaces")
    void create_throwsValidation_when_nameEmptyAfterTrim() {
        assertThatThrownBy(() -> service
                .create(new CreateEquipmentRequest(NO_BREAK_SPACE, null, tank.getId(), lyon.getId(), true)))
                .isInstanceOfSatisfying(ValidationException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("validation.equipment.name.required"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create turns the per-site unique constraint firing in a race into the duplicate 409 naming the site")
    void create_throwsDuplicate_when_siteNameConstraintFiresDuringSave() {
        stubTypeAndSite(tank, lyon);
        when(repository.existsByNameIgnoreCaseAndSiteId("Tank 1", lyon.getId())).thenReturn(false);
        when(repository.saveAndFlush(any(Equipment.class))).thenThrow(violation("uq_equipment_site_name"));

        assertThatThrownBy(
                () -> service.create(new CreateEquipmentRequest("Tank 1", null, tank.getId(), lyon.getId(), true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getParameters()).containsExactly("Tank 1", "Lyon Plant"));
    }

    @Test
    @DisplayName("create lets a foreign-key violation propagate instead of calling it a duplicate")
    void create_propagatesViolation_when_foreignKeyFires() {
        DataIntegrityViolationException other = violation("fk_equipment_site");
        stubTypeAndSite(tank, lyon);
        when(repository.existsByNameIgnoreCaseAndSiteId("Tank 1", lyon.getId())).thenReturn(false);
        when(repository.saveAndFlush(any(Equipment.class))).thenThrow(other);

        assertThatThrownBy(
                () -> service.create(new CreateEquipmentRequest("Tank 1", null, tank.getId(), lyon.getId(), true)))
                .isSameAs(other);
    }

    // ==================== read ====================

    @Test
    @DisplayName("findById throws ResourceNotFoundException with the equipment key when missing")
    void findById_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id)).isInstanceOfSatisfying(ResourceNotFoundException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.not.found.by.id"));
    }

    @Test
    @DisplayName("findAll maps type and site names into each row")
    void findAll_returnsRowsWithNames_when_equipmentExists() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(equipment), pageable, 1));

        Page<EquipmentResponse> page = service.findAll(Optional.of("tank"), pageable);

        assertThat(page.getContent()).singleElement().satisfies(row -> {
            assertThat(row.name()).isEqualTo("Tank 1");
            assertThat(row.equipmentTypeName()).isEqualTo("Tank");
            assertThat(row.siteName()).isEqualTo("Lyon Plant");
        });
    }

    @Test
    @DisplayName("findAll returns an empty page when there is no equipment")
    void findAll_returnsEmptyPage_when_noEquipment() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(Page.empty(pageable));

        Page<EquipmentResponse> page = service.findAll(Optional.empty(), pageable);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    // ==================== update ====================

    @Test
    @DisplayName("update throws ResourceNotFoundException when the equipment is missing")
    void update_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, update(Optional.of("X"), Optional.empty(), Optional.empty())))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("update refuses changing the type to an inactive one")
    void update_throwsBusinessRule_when_typeChangesToInactive() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(equipmentTypeRepository.findById(inactiveMixer.getId())).thenReturn(Optional.of(inactiveMixer));

        assertThatThrownBy(() -> service
                .update(id, update(Optional.empty(), Optional.of(inactiveMixer.getId()), Optional.empty())))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive"));
        assertThat(equipment.getEquipmentType()).isSameAs(tank);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update accepts the current type even though it has since been deactivated")
    void update_keepsInactiveType_when_sameTypeIdIsSent() {
        equipment.setEquipmentType(inactiveMixer);
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(equipmentTypeRepository.findById(inactiveMixer.getId())).thenReturn(Optional.of(inactiveMixer));
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        EquipmentResponse response = service.update(id, new UpdateEquipmentRequest(Optional.empty(),
                Optional.of("renamed"), Optional.of(inactiveMixer.getId()), Optional.empty(), Optional.empty()));

        assertThat(response.equipmentTypeName()).isEqualTo("Mixer");
        assertThat(response.description()).isEqualTo("renamed");
    }

    @Test
    @DisplayName("update with no type in the request never consults the type, so an inactive current type is fine")
    void update_keepsInactiveType_when_typeOmitted() {
        equipment.setEquipmentType(inactiveMixer);
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        service.update(id, update(Optional.empty(), Optional.empty(), Optional.empty()));

        verify(equipmentTypeRepository, never()).findById(any());
        assertThat(equipment.getEquipmentType()).isSameAs(inactiveMixer);
    }

    @Test
    @DisplayName("update moves the equipment to a different active type")
    void update_changesType_when_newTypeIsActive() {
        EquipmentType balance = EquipmentType.builder().id(UUID.randomUUID()).name("Balance").active(true).build();
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(equipmentTypeRepository.findById(balance.getId())).thenReturn(Optional.of(balance));
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        EquipmentResponse response =
                service.update(id, update(Optional.empty(), Optional.of(balance.getId()), Optional.empty()));

        assertThat(response.equipmentTypeName()).isEqualTo("Balance");
        assertThat(response.equipmentTypeId()).isEqualTo(balance.getId());
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException for an unknown type or site")
    void update_throwsNotFound_when_typeOrSiteUnknown() {
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(equipmentTypeRepository.findById(unknown)).thenReturn(Optional.empty());
        when(siteRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, update(Optional.empty(), Optional.of(unknown), Optional.empty())))
                .isInstanceOfSatisfying(ResourceNotFoundException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.not.found.by.id"));
        assertThatThrownBy(() -> service.update(id, update(Optional.empty(), Optional.empty(), Optional.of(unknown))))
                .isInstanceOfSatisfying(ResourceNotFoundException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.site.not.found.by.id"));
    }

    @Test
    @DisplayName("update refuses moving the equipment to an inactive site and leaves the entity unchanged")
    void update_throwsBusinessRule_when_siteChangesToInactive() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(siteRepository.findById(inactiveSite.getId())).thenReturn(Optional.of(inactiveSite));

        assertThatThrownBy(() -> service
                .update(id, update(Optional.empty(), Optional.empty(), Optional.of(inactiveSite.getId()))))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive");
                    assertThat(ex.getParameters()).containsExactly("Closed Plant");
                });
        assertThat(equipment.getSite()).isSameAs(lyon);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update accepts the current site even though it has since been deactivated")
    void update_keepsInactiveSite_when_sameSiteIdIsSent() {
        equipment.setSite(inactiveSite);
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(siteRepository.findById(inactiveSite.getId())).thenReturn(Optional.of(inactiveSite));
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        EquipmentResponse response = service.update(id, new UpdateEquipmentRequest(Optional.empty(),
                Optional.of("renamed"), Optional.empty(), Optional.of(inactiveSite.getId()), Optional.empty()));

        assertThat(response.siteName()).isEqualTo("Closed Plant");
        assertThat(response.description()).isEqualTo("renamed");
        verify(repository, never()).existsByNameIgnoreCaseAndSiteIdAndIdNot(any(), any(), any());
    }

    @Test
    @DisplayName("update refuses a rename onto another equipment of the same site, ignoring case")
    void update_throwsDuplicate_when_renamedOntoSiblingOnSameSite() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(repository.existsByNameIgnoreCaseAndSiteIdAndIdNot("tank 2", lyon.getId(), id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id, update(Optional.of(" tank 2"), Optional.empty(), Optional.empty())))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getParameters()).containsExactly("tank 2", "Lyon Plant"));
        assertThat(equipment.getName()).isEqualTo("Tank 1");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update probes the current name against the new site when only the site changes")
    void update_throwsDuplicateNamingNewSite_when_movedOntoSiteHoldingTheName() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(siteRepository.findById(orleans.getId())).thenReturn(Optional.of(orleans));
        when(repository.existsByNameIgnoreCaseAndSiteIdAndIdNot("Tank 1", orleans.getId(), id)).thenReturn(true);

        assertThatThrownBy(() -> service
                .update(id, update(Optional.empty(), Optional.empty(), Optional.of(orleans.getId()))))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getParameters()).containsExactly("Tank 1", "Orleans Plant"));
        assertThat(equipment.getSite()).isSameAs(lyon);
    }

    @Test
    @DisplayName("update moves the equipment to another site when the name is free there")
    void update_changesSite_when_nameFreeOnNewSite() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(siteRepository.findById(orleans.getId())).thenReturn(Optional.of(orleans));
        when(repository.existsByNameIgnoreCaseAndSiteIdAndIdNot("Tank 1", orleans.getId(), id)).thenReturn(false);
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        EquipmentResponse response =
                service.update(id, update(Optional.empty(), Optional.empty(), Optional.of(orleans.getId())));

        assertThat(response.siteName()).isEqualTo("Orleans Plant");
    }

    @Test
    @DisplayName("update with neither name nor site runs no duplicate probe")
    void update_runsNoProbe_when_nameAndSiteOmitted() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        service.update(id, new UpdateEquipmentRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(false)));

        assertThat(equipment.getActive()).isFalse();
        verify(repository, never()).existsByNameIgnoreCaseAndSiteIdAndIdNot(any(), any(), any());
    }

    @Test
    @DisplayName("update clears the description when a blank one is sent, and keeps it when none is sent")
    void update_clearsDescription_when_blankSent() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));
        when(repository.saveAndFlush(equipment)).thenReturn(equipment);

        service.update(id, new UpdateEquipmentRequest(Optional.empty(), Optional.of("  "), Optional.empty(),
                Optional.empty(), Optional.empty()));
        assertThat(equipment.getDescription()).isNull();

        equipment.setDescription("kept");
        service.update(id, update(Optional.empty(), Optional.empty(), Optional.empty()));
        assertThat(equipment.getDescription()).isEqualTo("kept");
    }

    @Test
    @DisplayName("update refuses a name that is empty once trimmed and leaves the entity unchanged")
    void update_throwsValidation_when_nameEmptyAfterTrim() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> service.update(id,
                update(Optional.of(NO_BREAK_SPACE), Optional.empty(), Optional.empty())))
                .isInstanceOf(ValidationException.class);
        assertThat(equipment.getName()).isEqualTo("Tank 1");
    }

    // ==================== delete ====================

    @Test
    @DisplayName("delete throws ResourceNotFoundException when the equipment is missing")
    void delete_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any(Equipment.class));
    }

    @Test
    @DisplayName("delete removes the equipment")
    void delete_removesEquipment_when_found() {
        when(repository.findById(id)).thenReturn(Optional.of(equipment));

        service.delete(id);

        verify(repository).delete(equipment);
    }

    // ==================== helpers ====================

    private void stubTypeAndSite(EquipmentType type, Site site) {
        when(equipmentTypeRepository.findById(type.getId())).thenReturn(Optional.of(type));
        when(siteRepository.findById(site.getId())).thenReturn(Optional.of(site));
    }

    private static UpdateEquipmentRequest update(Optional<String> name, Optional<UUID> typeId, Optional<UUID> siteId) {
        return new UpdateEquipmentRequest(name, Optional.empty(), typeId, siteId, Optional.empty());
    }

    private static DataIntegrityViolationException violation(String constraintName) {
        return new DataIntegrityViolationException("integrity violation", new ConstraintViolationException(
                "integrity violation", new SQLException("boom", "23505"), constraintName));
    }
}
