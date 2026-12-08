package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentTypeRepository;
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

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EquipmentTypeService Unit Tests")
class EquipmentTypeServiceTest {

    private static final String NO_BREAK_SPACE = String.valueOf((char) 0x00A0);

    @Mock
    private EquipmentTypeRepository repository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @InjectMocks
    private EquipmentTypeService service;

    private UUID id;
    private EquipmentType entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = EquipmentType.builder().id(id).name("Mixer").active(true).build();
    }

    // ==================== create ====================

    @Test
    @DisplayName("create saves a trimmed, active type when the name is free")
    void create_savesTrimmedActiveType_when_nameIsFree() {
        when(repository.existsByNameIgnoreCase("Mixer")).thenReturn(false);
        when(repository.saveAndFlush(any(EquipmentType.class))).thenAnswer(call -> call.getArgument(0));

        EquipmentTypeResponse response =
                service.create(new CreateEquipmentTypeRequest(NO_BREAK_SPACE + "  Mixer \t" + NO_BREAK_SPACE, null));

        ArgumentCaptor<EquipmentType> saved = ArgumentCaptor.forClass(EquipmentType.class);
        verify(repository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Mixer");
        assertThat(saved.getValue().getActive()).isTrue();
        assertThat(response.name()).isEqualTo("Mixer");
    }

    @Test
    @DisplayName("create honours an explicit inactive flag")
    void create_savesInactiveType_when_activeIsFalse() {
        when(repository.existsByNameIgnoreCase("Mixer")).thenReturn(false);
        when(repository.saveAndFlush(any(EquipmentType.class))).thenAnswer(call -> call.getArgument(0));

        EquipmentTypeResponse response = service.create(new CreateEquipmentTypeRequest("Mixer", false));

        assertThat(response.active()).isFalse();
    }

    @Test
    @DisplayName("create probes the trimmed name, so a case-different twin is refused with a 409 key")
    void create_throwsDuplicate_when_sameNameInOtherCase() {
        when(repository.existsByNameIgnoreCase("mixer")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateEquipmentTypeRequest(" mixer ", true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.name.already.exists");
                    assertThat(ex.getParameters()).containsExactly("mixer");
                });
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create refuses a name that is only no-break spaces, which @NotBlank lets through")
    void create_throwsValidation_when_nameEmptyAfterTrim() {
        assertThatThrownBy(() -> service.create(new CreateEquipmentTypeRequest(NO_BREAK_SPACE, true)))
                .isInstanceOfSatisfying(ValidationException.class,
                        ex -> assertThat(ex.getMessageKey()).isEqualTo("validation.equipment.type.name.required"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create turns the unique-name constraint firing in a race into the duplicate 409")
    void create_throwsDuplicate_when_uniqueConstraintFiresDuringSave() {
        when(repository.existsByNameIgnoreCase("Mixer")).thenReturn(false);
        when(repository.saveAndFlush(any(EquipmentType.class)))
                .thenThrow(violation("uq_equipment_type_name"));

        assertThatThrownBy(() -> service.create(new CreateEquipmentTypeRequest("Mixer", true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.name.already.exists");
                    assertThat(ex.getCause()).isInstanceOf(DataIntegrityViolationException.class);
                });
    }

    @Test
    @DisplayName("create lets an unrelated integrity violation propagate instead of calling it a duplicate")
    void create_propagatesViolation_when_otherConstraintFires() {
        DataIntegrityViolationException other = violation("chk_equipment_type_name_trimmed");
        when(repository.existsByNameIgnoreCase("Mixer")).thenReturn(false);
        when(repository.saveAndFlush(any(EquipmentType.class))).thenThrow(other);

        assertThatThrownBy(() -> service.create(new CreateEquipmentTypeRequest("Mixer", true))).isSameAs(other);
    }

    // ==================== read ====================

    @Test
    @DisplayName("findById returns the type")
    void findById_returnsResponse_when_found() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        assertThat(service.findById(id).name()).isEqualTo("Mixer");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException with the not-found key when missing")
    void findById_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id)).isInstanceOfSatisfying(ResourceNotFoundException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.not.found.by.id"));
    }

    @Test
    @DisplayName("findAll filters by trimmed search term")
    void findAll_filtersByName_when_searchGiven() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findByNameContainingIgnoreCase("mix", pageable))
                .thenReturn(new PageImpl<>(List.of(entity), pageable, 1));

        Page<EquipmentTypeResponse> page = service.findAll(Optional.of(" mix "), pageable);

        assertThat(page.getContent()).extracting(EquipmentTypeResponse::name).containsExactly("Mixer");
        verify(repository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("findAll ignores a blank search term and returns an empty page when there is nothing")
    void findAll_returnsEmptyPage_when_searchBlankAndNoRows() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<EquipmentTypeResponse> page = service.findAll(Optional.of("   "), pageable);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
        verify(repository, never()).findByNameContainingIgnoreCase(any(), any());
    }

    @Test
    @DisplayName("findAll returns an empty last page past the end")
    void findAll_returnsEmptyContent_when_pageBeyondLast() {
        Pageable pageable = PageRequest.of(5, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 3));

        Page<EquipmentTypeResponse> page = service.findAll(Optional.empty(), pageable);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    // ==================== update ====================

    @Test
    @DisplayName("update throws ResourceNotFoundException when the type is missing")
    void update_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, new UpdateEquipmentTypeRequest(Optional.of("X"), Optional.empty())))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update refuses a name another type already has, ignoring case")
    void update_throwsDuplicate_when_otherTypeHasTheName() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("tank", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id,
                new UpdateEquipmentTypeRequest(Optional.of(" tank"), Optional.empty())))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> assertThat(ex.getParameters())
                        .containsExactly("tank"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update applies a trimmed name and the active flag")
    void update_appliesTrimmedNameAndActive_when_present() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("Blender", id)).thenReturn(false);
        when(repository.saveAndFlush(entity)).thenReturn(entity);

        EquipmentTypeResponse response = service
                .update(id, new UpdateEquipmentTypeRequest(Optional.of(NO_BREAK_SPACE + "Blender "), Optional.of(false)));

        assertThat(response.name()).isEqualTo("Blender");
        assertThat(response.active()).isFalse();
    }

    @Test
    @DisplayName("update with no name leaves the name alone and runs no duplicate probe")
    void update_keepsName_when_onlyActiveSent() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.saveAndFlush(entity)).thenReturn(entity);

        EquipmentTypeResponse response =
                service.update(id, new UpdateEquipmentTypeRequest(Optional.empty(), Optional.of(false)));

        assertThat(response.name()).isEqualTo("Mixer");
        assertThat(response.active()).isFalse();
        verify(repository, never()).existsByNameIgnoreCaseAndIdNot(any(), any());
    }

    @Test
    @DisplayName("update refuses a name that is empty once trimmed")
    void update_throwsValidation_when_nameEmptyAfterTrim() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.update(id,
                new UpdateEquipmentTypeRequest(Optional.of(NO_BREAK_SPACE), Optional.empty())))
                .isInstanceOf(ValidationException.class);
        assertThat(entity.getName()).isEqualTo("Mixer");
    }

    // ==================== delete ====================

    @Test
    @DisplayName("delete throws ResourceNotFoundException when the type is missing")
    void delete_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("delete is refused with ResourceInUseException naming the type when equipment uses it")
    void delete_throwsInUse_when_equipmentUsesTheType() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(equipmentRepository.existsByEquipmentTypeId(id)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOfSatisfying(ResourceInUseException.class, ex -> {
            assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.in.use");
            assertThat(ex.getParameters()).containsExactly("Mixer");
        });
        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("delete removes an unused type")
    void delete_removesType_when_unused() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(equipmentRepository.existsByEquipmentTypeId(id)).thenReturn(false);

        service.delete(id);

        verify(repository).delete(entity);
        verify(repository).flush();
    }

    @Test
    @DisplayName("delete turns the equipment foreign key firing in a race into the in-use 409")
    void delete_throwsInUse_when_foreignKeyFiresDuringDelete() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(equipmentRepository.existsByEquipmentTypeId(id)).thenReturn(false);
        doThrow(violation("fk_equipment_equipment_type")).when(repository).flush();

        assertThatThrownBy(() -> service.delete(id)).isInstanceOfSatisfying(ResourceInUseException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.equipment.type.in.use"));
    }

    @Test
    @DisplayName("delete lets an unrelated integrity violation propagate")
    void delete_propagatesViolation_when_otherConstraintFires() {
        DataIntegrityViolationException other = violation("some_other_fk");
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(equipmentRepository.existsByEquipmentTypeId(id)).thenReturn(false);
        doThrow(other).when(repository).flush();

        assertThatThrownBy(() -> service.delete(id)).isSameAs(other);
    }

    private static DataIntegrityViolationException violation(String constraintName) {
        return new DataIntegrityViolationException("integrity violation", new ConstraintViolationException(
                "integrity violation", new SQLException("boom", "23505"), constraintName));
    }
}
