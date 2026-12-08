package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateInternalStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.InternalStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateInternalStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.InternalStatusReferenceDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for InternalStatusService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InternalStatusService Unit Tests")
class InternalStatusServiceTest {

    @Mock
    private InternalStatusReferenceDataRepository repository;

    @InjectMocks
    private InternalStatusService service;

    private UUID testId;
    private String testCode;
    private String testColor;
    private InternalStatus testEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testCode = "STATUS001";
        testColor = "#FF0000";
        testEntity = InternalStatus.builder().id(testId).code(testCode).color(testColor).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns InternalStatusResponse when internal status is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateInternalStatusRequest request = new CreateInternalStatusRequest(testCode, testColor);
        when(repository.existsByCode(testCode)).thenReturn(false);
        when(repository.save(any(InternalStatus.class))).thenReturn(testEntity);

        // When
        InternalStatusResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo(testCode);
        assertThat(result.color()).isEqualTo(testColor);
        verify(repository).existsByCode(testCode);
        verify(repository).save(any(InternalStatus.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when internal status code already exists")
    void create_throwsDuplicateException_when_internalStatusCodeExists() {
        // Given
        CreateInternalStatusRequest request = new CreateInternalStatusRequest(testCode, testColor);
        when(repository.existsByCode(testCode)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByCode(testCode);
        verify(repository, never()).save(any());
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns InternalStatusResponse when internal status exists")
    void getById_returnsResponse_when_internalStatusExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        InternalStatusResponse result = service.getById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.code()).isEqualTo(testCode);
        assertThat(result.color()).isEqualTo(testColor);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when internal status not found")
    void getById_throwsNotFoundException_when_internalStatusNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of InternalStatusResponse when internal statuses exist")
    void getAll_returnsPage_when_internalStatusesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<InternalStatus> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<InternalStatusResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no internal statuses exist")
    void getAll_returnsEmptyPage_when_noInternalStatusesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<InternalStatus> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<InternalStatusResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns InternalStatusResponse when internal status is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedCode = "STATUS002";
        String updatedColor = "#00FF00";
        UpdateInternalStatusRequest request = new UpdateInternalStatusRequest(Optional.of(updatedCode),
                Optional.of(updatedColor), Optional.empty(), Optional.empty(), Optional.empty());
        InternalStatus updatedEntity =
                InternalStatus.builder().id(testId).code(updatedCode).color(updatedColor).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByCodeAndIdNot(updatedCode, testId)).thenReturn(false);
        when(repository.save(any(InternalStatus.class))).thenReturn(updatedEntity);

        // When
        InternalStatusResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo(updatedCode);
        assertThat(result.color()).isEqualTo(updatedColor);
        verify(repository).findById(testId);
        verify(repository).existsByCodeAndIdNot(updatedCode, testId);
        verify(repository).save(any(InternalStatus.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when internal status not found")
    void update_throwsNotFoundException_when_internalStatusNotFound() {
        // Given
        UpdateInternalStatusRequest request = new UpdateInternalStatusRequest(Optional.of("UPDATED"),
                Optional.of("#0000FF"), Optional.empty(), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when new code already exists")
    void update_throwsDuplicateException_when_newCodeExists() {
        // Given
        String newCode = "STATUS002";
        UpdateInternalStatusRequest request = new UpdateInternalStatusRequest(Optional.of(newCode), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByCodeAndIdNot(newCode, testId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).findById(testId);
        verify(repository).existsByCodeAndIdNot(newCode, testId);
        verify(repository, never()).save(any());
    }

    // ==================== MP-706: usable in formula / default for new raw materials ====================

    @Nested
    @DisplayName("MP-706 flags")
    class Mp706Flags {

        private InternalStatus previousDefault;

        @BeforeEach
        void setUpPreviousDefault() {
            previousDefault = InternalStatus.builder().id(UUID.randomUUID()).code("EXPERIMENTAL").color("#FFAA00")
                    .defaultForNewRawMaterial(true).build();
        }

        private UpdateInternalStatusRequest flags(Optional<Boolean> active, Optional<Boolean> usableInFormula,
                Optional<Boolean> defaultForNewRawMaterial) {
            return new UpdateInternalStatusRequest(Optional.empty(), Optional.empty(), active, usableInFormula,
                    defaultForNewRawMaterial);
        }

        private void givenSaveReturnsEntity() {
            when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
            when(repository.save(any(InternalStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));
        }

        private void assertRefused(UpdateInternalStatusRequest request, String messageKey) {
            assertThatThrownBy(() -> service.update(testId, request))
                    .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                        assertThat(ex.getMessageKey()).isEqualTo(messageKey);
                        assertThat(ex.getParameters()).containsExactly(testCode);
                    });
            verify(repository, never()).save(any(InternalStatus.class));
            verify(repository, never()).saveAndFlush(any(InternalStatus.class));
        }

        @Test
        @DisplayName("create builds a status that is neither usable in formulas nor the default (AC3)")
        void create_savesBothFlagsFalse_when_newStatusCreated() {
            when(repository.existsByCode(testCode)).thenReturn(false);
            when(repository.save(any(InternalStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

            InternalStatusResponse result = service.create(new CreateInternalStatusRequest(testCode, testColor));

            ArgumentCaptor<InternalStatus> saved = ArgumentCaptor.forClass(InternalStatus.class);
            verify(repository).save(saved.capture());
            assertThat(saved.getValue().getUsableInFormula()).isFalse();
            assertThat(saved.getValue().getDefaultForNewRawMaterial()).isFalse();
            assertThat(result.usableInFormula()).isFalse();
            assertThat(result.defaultForNewRawMaterial()).isFalse();
        }

        @Test
        @DisplayName("update ticks and unticks usable in formula through the mapper and serves it")
        void update_setsUsableInFormula_when_flagSent() {
            givenSaveReturnsEntity();

            InternalStatusResponse ticked =
                    service.update(testId, flags(Optional.empty(), Optional.of(true), Optional.empty()));
            assertThat(ticked.usableInFormula()).isTrue();
            assertThat(testEntity.getUsableInFormula()).isTrue();

            InternalStatusResponse unticked =
                    service.update(testId, flags(Optional.empty(), Optional.of(false), Optional.empty()));
            assertThat(unticked.usableInFormula()).isFalse();
            verify(repository, never()).findByDefaultForNewRawMaterialTrue();
        }

        @Test
        @DisplayName("update leaves both flags unchanged when they are omitted")
        void update_keepsFlags_when_flagsOmitted() {
            testEntity.setUsableInFormula(true);
            testEntity.setDefaultForNewRawMaterial(true);
            givenSaveReturnsEntity();

            InternalStatusResponse result =
                    service.update(testId, new UpdateInternalStatusRequest(Optional.of(testCode),
                            Optional.of("#123456"), Optional.empty(), Optional.empty(), Optional.empty()));

            assertThat(result.usableInFormula()).isTrue();
            assertThat(result.defaultForNewRawMaterial()).isTrue();
            verify(repository, never()).findByDefaultForNewRawMaterialTrue();
        }

        @Test
        @DisplayName("update clears the previous default and flushes it before the new default is set (AC6)")
        void update_clearsPreviousDefaultBeforeSettingNew_when_madeDefault() {
            givenSaveReturnsEntity();
            when(repository.findByDefaultForNewRawMaterialTrue()).thenReturn(Optional.of(previousDefault));
            List<Boolean> newDefaultFlagAtFlush = new ArrayList<>();
            when(repository.saveAndFlush(previousDefault)).thenAnswer(invocation -> {
                newDefaultFlagAtFlush.add(testEntity.getDefaultForNewRawMaterial());
                return previousDefault;
            });

            InternalStatusResponse result =
                    service.update(testId, flags(Optional.empty(), Optional.empty(), Optional.of(true)));

            assertThat(result.defaultForNewRawMaterial()).isTrue();
            assertThat(previousDefault.getDefaultForNewRawMaterial()).isFalse();
            assertThat(newDefaultFlagAtFlush).containsExactly(false);
            InOrder inOrder = inOrder(repository);
            inOrder.verify(repository).saveAndFlush(previousDefault);
            inOrder.verify(repository).save(testEntity);
        }

        @Test
        @DisplayName("update sets the default without clearing anything when there was no default")
        void update_setsDefault_when_noPreviousDefault() {
            givenSaveReturnsEntity();
            when(repository.findByDefaultForNewRawMaterialTrue()).thenReturn(Optional.empty());

            InternalStatusResponse result =
                    service.update(testId, flags(Optional.empty(), Optional.empty(), Optional.of(true)));

            assertThat(result.defaultForNewRawMaterial()).isTrue();
            verify(repository, never()).saveAndFlush(any(InternalStatus.class));
        }

        @Test
        @DisplayName("update does not look for a previous default when the status already is the default")
        void update_skipsClearing_when_alreadyDefault() {
            testEntity.setDefaultForNewRawMaterial(true);
            givenSaveReturnsEntity();

            InternalStatusResponse result =
                    service.update(testId, flags(Optional.empty(), Optional.empty(), Optional.of(true)));

            assertThat(result.defaultForNewRawMaterial()).isTrue();
            verify(repository, never()).findByDefaultForNewRawMaterialTrue();
            verify(repository, never()).saveAndFlush(any(InternalStatus.class));
        }

        @Test
        @DisplayName("update allows removing the default flag; no other status becomes the default")
        void update_unsetsDefault_when_falseSent() {
            testEntity.setDefaultForNewRawMaterial(true);
            givenSaveReturnsEntity();

            InternalStatusResponse result =
                    service.update(testId, flags(Optional.empty(), Optional.empty(), Optional.of(false)));

            assertThat(result.defaultForNewRawMaterial()).isFalse();
            verify(repository, never()).findByDefaultForNewRawMaterialTrue();
        }

        @Test
        @DisplayName("update allows deactivating the default when the same request removes the default flag")
        void update_deactivates_when_defaultFlagRemovedInSameRequest() {
            testEntity.setDefaultForNewRawMaterial(true);
            givenSaveReturnsEntity();

            InternalStatusResponse result =
                    service.update(testId, flags(Optional.of(false), Optional.empty(), Optional.of(false)));

            assertThat(result.active()).isFalse();
            assertThat(result.defaultForNewRawMaterial()).isFalse();
        }

        @Test
        @DisplayName("update refuses to make an inactive status the default")
        void update_throwsBusinessRule_when_inactiveStatusMadeDefault() {
            testEntity.setActive(false);
            when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

            assertRefused(flags(Optional.empty(), Optional.empty(), Optional.of(true)),
                    "exception.internal.status.default.must.be.active");
            assertThat(testEntity.getDefaultForNewRawMaterial()).isFalse();
            verify(repository, never()).findByDefaultForNewRawMaterialTrue();
        }

        @Test
        @DisplayName("update refuses to deactivate a status and make it the default in one request")
        void update_throwsBusinessRule_when_deactivatedAndMadeDefaultTogether() {
            when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

            assertRefused(flags(Optional.of(false), Optional.empty(), Optional.of(true)),
                    "exception.internal.status.default.must.be.active");
        }

        @Test
        @DisplayName("update refuses to deactivate the default status, even alongside other changes")
        void update_throwsBusinessRule_when_defaultDeactivated() {
            testEntity.setDefaultForNewRawMaterial(true);
            when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

            assertRefused(flags(Optional.of(false), Optional.of(true), Optional.empty()),
                    "exception.internal.status.default.cannot.be.deactivated");
            assertThat(testEntity.getActive()).isTrue();
            assertThat(testEntity.getUsableInFormula()).isFalse();
        }
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when internal status exists")
    void delete_succeeds_when_internalStatusExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when internal status not found")
    void delete_throwsNotFoundException_when_internalStatusNotFound() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
