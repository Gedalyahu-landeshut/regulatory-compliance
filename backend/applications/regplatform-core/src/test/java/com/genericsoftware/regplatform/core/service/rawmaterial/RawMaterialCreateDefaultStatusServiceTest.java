package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialInternalStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialInternalStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.InternalStatusReferenceDataRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the internal status a new raw material gets from
 * {@link RawMaterialService#create(CreateRawMaterialRequest)}: without {@code internalStatusId} it gets the status an
 * administrator flagged as the default - whatever its code - and creation is refused when no status is flagged
 * (MP-706); with {@code internalStatusId} it gets that status, which must exist and be active. Every refusal writes
 * nothing. Only the collaborators the create path touches are mocked.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialService create default internal status Unit Tests")
class RawMaterialCreateDefaultStatusServiceTest {

    private static final String COMMERCIAL_NAME = "Glycerin USP";

    @Mock
    private RawMaterialRepository repository;

    @Mock
    private RawmaterialInternalStatusRepository internalStatusRepository;

    @Mock
    private InternalStatusReferenceDataRepository internalStatusRefRepository;

    @InjectMocks
    private RawMaterialService service;

    private static final String CHOSEN_CODE = "Approved";

    private static CreateRawMaterialRequest request() {
        return new CreateRawMaterialRequest(COMMERCIAL_NAME, null, null, null, null);
    }

    private static CreateRawMaterialRequest requestWithStatus(UUID internalStatusId) {
        return new CreateRawMaterialRequest(COMMERCIAL_NAME, null, null, null, internalStatusId);
    }

    private static InternalStatus chosenStatus(boolean active) {
        return InternalStatus.builder().id(UUID.randomUUID()).code(CHOSEN_CODE).active(active)
                .defaultForNewRawMaterial(false).build();
    }

    @Test
    @DisplayName("create assigns the status flagged as the default, whatever its code (AC7)")
    void create_assignsFlaggedDefaultStatus_when_defaultExists() {
        // Given - a code the old rule ("Experimental") would not have found
        InternalStatus pilot =
                InternalStatus.builder().id(UUID.randomUUID()).code("Pilot").defaultForNewRawMaterial(true).build();
        UUID rawMaterialId = UUID.randomUUID();
        when(repository.existsByCommercialName(COMMERCIAL_NAME)).thenReturn(false);
        when(internalStatusRefRepository.findByDefaultForNewRawMaterialTrue()).thenReturn(Optional.of(pilot));
        when(repository.save(any(RawMaterial.class)))
                .thenReturn(RawMaterial.builder().id(rawMaterialId).commercialName(COMMERCIAL_NAME).build());

        // When
        RawMaterialResponse response = service.create(request());

        // Then
        assertThat(response.id()).isEqualTo(rawMaterialId);
        ArgumentCaptor<RawmaterialInternalStatus> assigned = ArgumentCaptor.forClass(RawmaterialInternalStatus.class);
        verify(internalStatusRepository).save(assigned.capture());
        assertThat(assigned.getValue().getRawmaterialId()).isEqualTo(rawMaterialId);
        assertThat(assigned.getValue().getInternalStatusId()).isEqualTo(pilot.getId());
        verify(internalStatusRefRepository, never()).findById(any(UUID.class));
    }

    @Test
    @DisplayName("create is refused and writes nothing when no status is the default (AC7)")
    void create_throwsBusinessRule_when_noDefaultStatus() {
        // Given
        when(repository.existsByCommercialName(COMMERCIAL_NAME)).thenReturn(false);
        when(internalStatusRefRepository.findByDefaultForNewRawMaterialTrue()).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> service.create(request())).isInstanceOfSatisfying(BusinessRuleException.class,
                ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.raw.material.no.default.internal.status");
                    assertThat(ex.getParameters()).isEmpty();
                });
        verify(repository, never()).save(any(RawMaterial.class));
        verify(internalStatusRepository, never()).save(any(RawmaterialInternalStatus.class));
    }

    @Test
    @DisplayName("create assigns the chosen status and does not look up the default")
    void create_assignsChosenStatus_when_internalStatusIdGiven() {
        // Given
        InternalStatus chosen = chosenStatus(true);
        UUID rawMaterialId = UUID.randomUUID();
        when(repository.existsByCommercialName(COMMERCIAL_NAME)).thenReturn(false);
        when(internalStatusRefRepository.findById(chosen.getId())).thenReturn(Optional.of(chosen));
        when(repository.save(any(RawMaterial.class)))
                .thenReturn(RawMaterial.builder().id(rawMaterialId).commercialName(COMMERCIAL_NAME).build());

        // When
        RawMaterialResponse response = service.create(requestWithStatus(chosen.getId()));

        // Then
        assertThat(response.id()).isEqualTo(rawMaterialId);
        ArgumentCaptor<RawmaterialInternalStatus> assigned = ArgumentCaptor.forClass(RawmaterialInternalStatus.class);
        verify(internalStatusRepository).save(assigned.capture());
        assertThat(assigned.getValue().getRawmaterialId()).isEqualTo(rawMaterialId);
        assertThat(assigned.getValue().getInternalStatusId()).isEqualTo(chosen.getId());
        assertThat(assigned.getValue().getInternalStatus()).isSameAs(chosen);
        verify(internalStatusRefRepository, never()).findByDefaultForNewRawMaterialTrue();
    }

    @Test
    @DisplayName("create is refused and writes nothing when the chosen status is inactive")
    void create_throwsBusinessRule_when_chosenStatusInactive() {
        // Given
        InternalStatus inactive = chosenStatus(false);
        when(repository.existsByCommercialName(COMMERCIAL_NAME)).thenReturn(false);
        when(internalStatusRefRepository.findById(inactive.getId())).thenReturn(Optional.of(inactive));

        // When / Then
        assertThatThrownBy(() -> service.create(requestWithStatus(inactive.getId())))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.reference.data.inactive");
                    assertThat(ex.getParameters()).containsExactly(CHOSEN_CODE);
                });
        verify(repository, never()).save(any(RawMaterial.class));
        verifyNoInteractions(internalStatusRepository);
        verify(internalStatusRefRepository, never()).findByDefaultForNewRawMaterialTrue();
    }

    @Test
    @DisplayName("create is refused with not found and writes nothing when the chosen status does not exist")
    void create_throwsResourceNotFound_when_chosenStatusUnknown() {
        // Given
        UUID unknownId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(repository.existsByCommercialName(COMMERCIAL_NAME)).thenReturn(false);
        when(internalStatusRefRepository.findById(unknownId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> service.create(requestWithStatus(unknownId)))
                .isInstanceOfSatisfying(ResourceNotFoundException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.internal.status.not.found.by.id");
                    assertThat(ex.getParameters()).containsExactly(unknownId);
                });
        verify(repository, never()).save(any(RawMaterial.class));
        verifyNoInteractions(internalStatusRepository);
        verify(internalStatusRefRepository, never()).findByDefaultForNewRawMaterialTrue();
    }
}
