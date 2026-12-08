package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Action;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateActionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.ActionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateActionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ActionRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActionService Unit Tests")
class ActionServiceTest {

    private static final String NO_BREAK_SPACE = String.valueOf((char) 0x00A0);

    @Mock
    private ActionRepository repository;

    @InjectMocks
    private ActionService service;

    private UUID id;
    private Action entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = Action.builder().id(id).name("Weigh").active(true).build();
    }

    // ==================== create ====================

    @Test
    @DisplayName("create saves a trimmed, active type when the name is free")
    void create_savesTrimmedActiveType_when_nameIsFree() {
        when(repository.existsByNameIgnoreCase("Weigh")).thenReturn(false);
        when(repository.saveAndFlush(any(Action.class))).thenAnswer(call -> call.getArgument(0));

        ActionResponse response =
                service.create(new CreateActionRequest(NO_BREAK_SPACE + "  Weigh \t" + NO_BREAK_SPACE, null));

        ArgumentCaptor<Action> saved = ArgumentCaptor.forClass(Action.class);
        verify(repository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Weigh");
        assertThat(saved.getValue().getActive()).isTrue();
        assertThat(response.name()).isEqualTo("Weigh");
    }

    @Test
    @DisplayName("create honours an explicit inactive flag")
    void create_savesInactiveType_when_activeIsFalse() {
        when(repository.existsByNameIgnoreCase("Weigh")).thenReturn(false);
        when(repository.saveAndFlush(any(Action.class))).thenAnswer(call -> call.getArgument(0));

        ActionResponse response = service.create(new CreateActionRequest("Weigh", false));

        assertThat(response.active()).isFalse();
    }

    @Test
    @DisplayName("create probes the trimmed name, so a case-different twin is refused with a 409 key")
    void create_throwsDuplicate_when_sameNameInOtherCase() {
        when(repository.existsByNameIgnoreCase("weigh")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateActionRequest(" weigh ", true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.action.name.already.exists");
                    assertThat(ex.getParameters()).containsExactly("weigh");
                });
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create refuses a name that is only no-break spaces, which @NotBlank lets through")
    void create_throwsValidation_when_nameEmptyAfterTrim() {
        assertThatThrownBy(() -> service.create(new CreateActionRequest(NO_BREAK_SPACE, true))).isInstanceOfSatisfying(
                ValidationException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("validation.action.name.required"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("create turns the unique-name constraint firing in a race into the duplicate 409")
    void create_throwsDuplicate_when_uniqueConstraintFiresDuringSave() {
        when(repository.existsByNameIgnoreCase("Weigh")).thenReturn(false);
        when(repository.saveAndFlush(any(Action.class)))
                .thenThrow(violation("uq_action_name"));

        assertThatThrownBy(() -> service.create(new CreateActionRequest("Weigh", true)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.action.name.already.exists");
                    assertThat(ex.getCause()).isInstanceOf(DataIntegrityViolationException.class);
                });
    }

    @Test
    @DisplayName("create lets an unrelated integrity violation propagate instead of calling it a duplicate")
    void create_propagatesViolation_when_otherConstraintFires() {
        DataIntegrityViolationException other = violation("chk_action_name_trimmed");
        when(repository.existsByNameIgnoreCase("Weigh")).thenReturn(false);
        when(repository.saveAndFlush(any(Action.class))).thenThrow(other);

        assertThatThrownBy(() -> service.create(new CreateActionRequest("Weigh", true))).isSameAs(other);
    }

    // ==================== read ====================

    @Test
    @DisplayName("findById returns the type")
    void findById_returnsResponse_when_found() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        assertThat(service.findById(id).name()).isEqualTo("Weigh");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException with the not-found key when missing")
    void findById_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id)).isInstanceOfSatisfying(ResourceNotFoundException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.action.not.found.by.id"));
    }

    @Test
    @DisplayName("findAll filters by trimmed search term")
    void findAll_filtersByName_when_searchGiven() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findByNameContainingIgnoreCase("wei", pageable))
                .thenReturn(new PageImpl<>(List.of(entity), pageable, 1));

        Page<ActionResponse> page = service.findAll(Optional.of(" wei "), pageable);

        assertThat(page.getContent()).extracting(ActionResponse::name).containsExactly("Weigh");
        verify(repository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("findAll ignores a blank search term and returns an empty page when there is nothing")
    void findAll_returnsEmptyPage_when_searchBlankAndNoRows() {
        Pageable pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<ActionResponse> page = service.findAll(Optional.of("   "), pageable);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
        verify(repository, never()).findByNameContainingIgnoreCase(any(), any());
    }

    @Test
    @DisplayName("findAll returns an empty last page past the end")
    void findAll_returnsEmptyContent_when_pageBeyondLast() {
        Pageable pageable = PageRequest.of(5, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 3));

        Page<ActionResponse> page = service.findAll(Optional.empty(), pageable);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    // ==================== update ====================

    @Test
    @DisplayName("update throws ResourceNotFoundException when the type is missing")
    void update_throwsNotFound_when_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, new UpdateActionRequest(Optional.of("X"), Optional.empty())))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update refuses a name another type already has, ignoring case")
    void update_throwsDuplicate_when_otherTypeHasTheName() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("stir", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id,
                new UpdateActionRequest(Optional.of(" stir"), Optional.empty())))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> assertThat(ex.getParameters())
                        .containsExactly("stir"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("update applies a trimmed name and the active flag")
    void update_appliesTrimmedNameAndActive_when_present() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("Heat", id)).thenReturn(false);
        when(repository.saveAndFlush(entity)).thenReturn(entity);

        ActionResponse response = service
                .update(id, new UpdateActionRequest(Optional.of(NO_BREAK_SPACE + "Heat "), Optional.of(false)));

        assertThat(response.name()).isEqualTo("Heat");
        assertThat(response.active()).isFalse();
    }

    @Test
    @DisplayName("update with no name leaves the name alone and runs no duplicate probe")
    void update_keepsName_when_onlyActiveSent() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.saveAndFlush(entity)).thenReturn(entity);

        ActionResponse response =
                service.update(id, new UpdateActionRequest(Optional.empty(), Optional.of(false)));

        assertThat(response.name()).isEqualTo("Weigh");
        assertThat(response.active()).isFalse();
        verify(repository, never()).existsByNameIgnoreCaseAndIdNot(any(), any());
    }

    @Test
    @DisplayName("update refuses a name that is empty once trimmed")
    void update_throwsValidation_when_nameEmptyAfterTrim() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.update(id,
                new UpdateActionRequest(Optional.of(NO_BREAK_SPACE), Optional.empty())))
                .isInstanceOf(ValidationException.class);
        assertThat(entity.getName()).isEqualTo("Weigh");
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
    @DisplayName("delete removes the action")
    void delete_removesAction_when_found() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }

    private static DataIntegrityViolationException violation(String constraintName) {
        return new DataIntegrityViolationException("integrity violation", new ConstraintViolationException(
                "integrity violation", new SQLException("boom", "23505"), constraintName));
    }
}
