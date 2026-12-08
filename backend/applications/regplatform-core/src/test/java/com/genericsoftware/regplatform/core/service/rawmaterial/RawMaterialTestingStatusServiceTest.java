package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialTestingStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialTestingStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialTestingStatusRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialTestingStatusService Unit Tests")
class RawMaterialTestingStatusServiceTest {

    @Mock
    private RawMaterialTestingStatusRepository testingStatusRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @InjectMocks
    private RawMaterialTestingStatusService service;

    private final UUID rawMaterialId = UUID.randomUUID();
    private final UUID testingStatusId = UUID.randomUUID();
    private final String username = "testuser";

    private RawMaterial createTestRawMaterial() {
        return RawMaterial.builder().id(rawMaterialId).commercialName("Test Raw Material").build();
    }

    private RawMaterialTestingStatus createTestTestingStatus() {
        RawMaterial rawMaterial = createTestRawMaterial();
        return RawMaterialTestingStatus.builder().id(testingStatusId).rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("No animal testing performed").build();
    }

    // CREATE Tests
    @Test
    @DisplayName("createTestingStatus_success_whenNewStatusCreated")
    void createTestingStatus_success_whenNewStatusCreated() {
        // Given
        RawMaterial rawMaterial = createTestRawMaterial();
        CreateRawMaterialTestingStatusRequest request = new CreateRawMaterialTestingStatusRequest(true, "Compliant");

        RawMaterialTestingStatus newStatus = RawMaterialTestingStatus.builder().id(testingStatusId)
                .rawMaterial(rawMaterial).noAnimalTestingAfterMarch2009(true).comment("Compliant").build();

        when(rawMaterialRepository.findById(rawMaterialId)).thenReturn(Optional.of(rawMaterial));
        when(testingStatusRepository.existsByRawMaterial(rawMaterial)).thenReturn(false);
        when(testingStatusRepository.save(any(RawMaterialTestingStatus.class))).thenReturn(newStatus);

        // When
        RawMaterialTestingStatusResponse response = service.createTestingStatus(rawMaterialId, request);

        // Then
        assertThat(response).isNotNull().extracting("id", "rawMaterialId", "noAnimalTestingAfterMarch2009", "comment")
                .containsExactly(testingStatusId, rawMaterialId, true, "Compliant");

        verify(rawMaterialRepository).findById(rawMaterialId);
        verify(testingStatusRepository).existsByRawMaterial(rawMaterial);
        verify(testingStatusRepository).save(any(RawMaterialTestingStatus.class));
    }

    @Test
    @DisplayName("createTestingStatus_returnExisting_whenStatusAlreadyExists")
    void createTestingStatus_returnExisting_whenStatusAlreadyExists() {
        // Given
        RawMaterial rawMaterial = createTestRawMaterial();
        CreateRawMaterialTestingStatusRequest request = new CreateRawMaterialTestingStatusRequest(true, "Compliant");
        RawMaterialTestingStatus existingStatus = createTestTestingStatus();

        when(rawMaterialRepository.findById(rawMaterialId)).thenReturn(Optional.of(rawMaterial));
        when(testingStatusRepository.existsByRawMaterial(rawMaterial)).thenReturn(true);
        when(testingStatusRepository.findByRawMaterial(rawMaterial)).thenReturn(Optional.of(existingStatus));

        // When
        RawMaterialTestingStatusResponse response = service.createTestingStatus(rawMaterialId, request);

        // Then
        assertThat(response).isNotNull().extracting("id", "rawMaterialId").containsExactly(testingStatusId,
                rawMaterialId);

        verify(rawMaterialRepository).findById(rawMaterialId);
        verify(testingStatusRepository).existsByRawMaterial(rawMaterial);
        verify(testingStatusRepository, never()).save(any(RawMaterialTestingStatus.class));
    }

    @Test
    @DisplayName("createTestingStatus_throwException_whenRawMaterialNotFound")
    void createTestingStatus_throwException_whenRawMaterialNotFound() {
        // Given
        CreateRawMaterialTestingStatusRequest request = new CreateRawMaterialTestingStatusRequest(true, "Compliant");

        when(rawMaterialRepository.findById(rawMaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.createTestingStatus(rawMaterialId, request))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("exception.raw.material.not.found.by.id");

        verify(rawMaterialRepository).findById(rawMaterialId);
        verify(testingStatusRepository, never()).save(any(RawMaterialTestingStatus.class));
    }

    // READ Tests
    @Test
    @DisplayName("getTestingStatus_success_whenStatusExists")
    void getTestingStatus_success_whenStatusExists() {
        // Given
        RawMaterialTestingStatus testingStatus = createTestTestingStatus();

        when(testingStatusRepository.findByRawMaterialId(rawMaterialId)).thenReturn(Optional.of(testingStatus));

        // When
        RawMaterialTestingStatusResponse response = service.getTestingStatus(rawMaterialId);

        // Then
        assertThat(response).isNotNull().extracting("id", "rawMaterialId", "noAnimalTestingAfterMarch2009")
                .containsExactly(testingStatusId, rawMaterialId, true);

        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
    }

    @Test
    @DisplayName("getTestingStatus_throwException_whenStatusNotFound")
    void getTestingStatus_throwException_whenStatusNotFound() {
        // Given
        when(testingStatusRepository.findByRawMaterialId(rawMaterialId))
            .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getTestingStatus(rawMaterialId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("exception.testing.status.not.found.by.raw.material.id");

        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
    }

    @Test
    @DisplayName("getTestingStatusById_success_whenStatusExists")
    void getTestingStatusById_success_whenStatusExists() {
        // Given
        RawMaterialTestingStatus testingStatus = createTestTestingStatus();

        when(testingStatusRepository.findById(testingStatusId)).thenReturn(Optional.of(testingStatus));

        // When
        RawMaterialTestingStatusResponse response = service.getTestingStatusById(testingStatusId);

        // Then
        assertThat(response).isNotNull().extracting("id", "rawMaterialId").containsExactly(testingStatusId,
                rawMaterialId);

        verify(testingStatusRepository).findById(testingStatusId);
    }

    @Test
    @DisplayName("getTestingStatusById_throwException_whenStatusNotFound")
    void getTestingStatusById_throwException_whenStatusNotFound() {
        // Given
        when(testingStatusRepository.findById(testingStatusId))
            .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getTestingStatusById(testingStatusId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("exception.testing.status.not.found.by.id");

        verify(testingStatusRepository).findById(testingStatusId);
    }

    // UPDATE Tests
    @Test
    @DisplayName("updateTestingStatus_success_whenPartialUpdateProvided")
    void updateTestingStatus_success_whenPartialUpdateProvided() {
        // Given
        RawMaterialTestingStatus testingStatus = createTestTestingStatus();
        UpdateRawMaterialTestingStatusRequest request =
                new UpdateRawMaterialTestingStatusRequest(false, "Updated comment");

        RawMaterialTestingStatus updated =
                RawMaterialTestingStatus.builder().id(testingStatusId).rawMaterial(testingStatus.getRawMaterial())
                        .noAnimalTestingAfterMarch2009(false).comment("Updated comment").build();

        when(testingStatusRepository.findByRawMaterialId(rawMaterialId)).thenReturn(Optional.of(testingStatus));
        when(testingStatusRepository.save(any(RawMaterialTestingStatus.class))).thenReturn(updated);

        // When
        RawMaterialTestingStatusResponse response = service.updateTestingStatus(rawMaterialId, request);

        // Then
        assertThat(response).isNotNull().extracting("noAnimalTestingAfterMarch2009", "comment").containsExactly(false,
                "Updated comment");

        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
        verify(testingStatusRepository).save(any(RawMaterialTestingStatus.class));
    }

    @Test
    @DisplayName("updateTestingStatus_success_whenOnlyOneFieldUpdated")
    void updateTestingStatus_success_whenOnlyOneFieldUpdated() {
        // Given
        RawMaterialTestingStatus testingStatus = createTestTestingStatus();
        UpdateRawMaterialTestingStatusRequest request =
                new UpdateRawMaterialTestingStatusRequest(null, "Only comment updated");

        when(testingStatusRepository.findByRawMaterialId(rawMaterialId)).thenReturn(Optional.of(testingStatus));
        when(testingStatusRepository.save(any(RawMaterialTestingStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RawMaterialTestingStatusResponse response = service.updateTestingStatus(rawMaterialId, request);

        // Then
        assertThat(response).isNotNull().extracting("comment").isEqualTo("Only comment updated");

        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
        verify(testingStatusRepository).save(any(RawMaterialTestingStatus.class));
    }

    @Test
    @DisplayName("updateTestingStatus_throwException_whenStatusNotFound")
    void updateTestingStatus_throwException_whenStatusNotFound() {
        // Given
        UpdateRawMaterialTestingStatusRequest request = new UpdateRawMaterialTestingStatusRequest(true, null);

        when(testingStatusRepository.findByRawMaterialId(rawMaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.updateTestingStatus(rawMaterialId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("exception.testing.status.not.found.by.raw.material.id");

        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
        verify(testingStatusRepository, never()).save(any(RawMaterialTestingStatus.class));
    }

    @Test
    @DisplayName("updateTestingStatusById_success_whenStatusExists")
    void updateTestingStatusById_success_whenStatusExists() {
        // Given
        RawMaterialTestingStatus testingStatus = createTestTestingStatus();
        UpdateRawMaterialTestingStatusRequest request = new UpdateRawMaterialTestingStatusRequest(false, null);

        when(testingStatusRepository.findById(testingStatusId)).thenReturn(Optional.of(testingStatus));
        when(testingStatusRepository.save(any(RawMaterialTestingStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RawMaterialTestingStatusResponse response = service.updateTestingStatusById(testingStatusId, request);

        // Then
        assertThat(response).isNotNull();

        verify(testingStatusRepository).findById(testingStatusId);
        verify(testingStatusRepository).save(any(RawMaterialTestingStatus.class));
    }

    // DELETE Tests
    @Test
    @DisplayName("deleteTestingStatus_success_whenStatusExists")
    void deleteTestingStatus_success_whenStatusExists() {
        // Given
        RawMaterialTestingStatus testingStatus = createTestTestingStatus();

        when(testingStatusRepository.findByRawMaterialId(rawMaterialId)).thenReturn(Optional.of(testingStatus));

        // When
        service.deleteTestingStatus(rawMaterialId);

        // Then
        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
        verify(testingStatusRepository).delete(testingStatus);
    }

    @Test
    @DisplayName("deleteTestingStatus_throwException_whenStatusNotFound")
    void deleteTestingStatus_throwException_whenStatusNotFound() {
        // Given
        when(testingStatusRepository.findByRawMaterialId(rawMaterialId))
            .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.deleteTestingStatus(rawMaterialId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("exception.testing.status.not.found.by.raw.material.id");

        verify(testingStatusRepository).findByRawMaterialId(rawMaterialId);
        verify(testingStatusRepository, never()).delete(any(RawMaterialTestingStatus.class));
    }

    @Test
    @DisplayName("deleteTestingStatusById_success_whenStatusExists")
    void deleteTestingStatusById_success_whenStatusExists() {
        // Given
        when(testingStatusRepository.existsById(testingStatusId))
            .thenReturn(true);

        // When
        service.deleteTestingStatusById(testingStatusId);

        // Then
        verify(testingStatusRepository).existsById(testingStatusId);
        verify(testingStatusRepository).deleteById(testingStatusId);
    }

    @Test
    @DisplayName("deleteTestingStatusById_throwException_whenStatusNotFound")
    void deleteTestingStatusById_throwException_whenStatusNotFound() {
        // Given
        when(testingStatusRepository.existsById(testingStatusId))
            .thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteTestingStatusById(testingStatusId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("exception.testing.status.not.found.by.id");

        verify(testingStatusRepository).existsById(testingStatusId);
        verify(testingStatusRepository, never()).deleteById(testingStatusId);
    }
}
