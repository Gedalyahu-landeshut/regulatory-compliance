package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialManufacturerResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialManufacturerRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RawmaterialManufacturerService.
 *
 * <p>
 * Tests CRUD operations, one-to-one duplicate enforcement, and not-found error handling.
 *
 * @since 3.1.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawmaterialManufacturerService Unit Tests")
class RawmaterialManufacturerServiceTest {

    @Mock
    private RawmaterialManufacturerRepository repository;

    @InjectMocks
    private RawmaterialManufacturerService service;

    private UUID testId;
    private UUID testRawmaterialId;
    private UUID testManufacturerCompanyId;
    private UUID testManufacturerSiteId;
    private RawmaterialManufacturer testEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testRawmaterialId = UUID.randomUUID();
        testManufacturerCompanyId = UUID.randomUUID();
        testManufacturerSiteId = UUID.randomUUID();

        testEntity = RawmaterialManufacturer.builder().id(testId).rawmaterialId(testRawmaterialId)
                .manufacturerCompanyId(testManufacturerCompanyId).manufacturerSiteId(testManufacturerSiteId).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns RawmaterialManufacturerResponse when no manufacturer assigned yet")
    void create_returnsResponse_when_noManufacturerAssignedYet() {
        // Given
        CreateRawmaterialManufacturerRequest request = new CreateRawmaterialManufacturerRequest(testRawmaterialId,
                testManufacturerCompanyId, testManufacturerSiteId);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(false);
        when(repository.save(any(RawmaterialManufacturer.class))).thenReturn(testEntity);

        // When
        RawmaterialManufacturerResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.manufacturerCompanyId()).isEqualTo(testManufacturerCompanyId);
        assertThat(result.manufacturerSiteId()).isEqualTo(testManufacturerSiteId);
        verify(repository).existsByRawmaterialId(testRawmaterialId);
        verify(repository).save(any(RawmaterialManufacturer.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when raw material already has a manufacturer")
    void create_throwsDuplicateException_when_manufacturerAlreadyExists() {
        // Given
        CreateRawmaterialManufacturerRequest request =
                new CreateRawmaterialManufacturerRequest(testRawmaterialId, testManufacturerCompanyId, null);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByRawmaterialId(testRawmaterialId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create works without a manufacturer site (site is optional)")
    void create_returnsResponse_when_noSiteProvided() {
        // Given
        RawmaterialManufacturer entityWithoutSite =
                RawmaterialManufacturer.builder().id(testId).rawmaterialId(testRawmaterialId)
                        .manufacturerCompanyId(testManufacturerCompanyId).manufacturerSiteId(null).build();
        CreateRawmaterialManufacturerRequest request =
                new CreateRawmaterialManufacturerRequest(testRawmaterialId, testManufacturerCompanyId, null);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(false);
        when(repository.save(any(RawmaterialManufacturer.class))).thenReturn(entityWithoutSite);

        // When
        RawmaterialManufacturerResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.manufacturerSiteId()).isNull();
        verify(repository).save(any(RawmaterialManufacturer.class));
    }

    // ==================== Get By RawmaterialId Tests ====================

    @Test
    @DisplayName("getByRawmaterialId returns response when manufacturer assignment exists")
    void getByRawmaterialId_returnsResponse_when_assignmentExists() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.of(testEntity));

        // When
        RawmaterialManufacturerResponse result = service.getByRawmaterialId(testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.manufacturerCompanyId()).isEqualTo(testManufacturerCompanyId);
        verify(repository).findByRawmaterialId(testRawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId throws ResourceNotFoundException when no manufacturer assigned")
    void getByRawmaterialId_throwsNotFoundException_when_noAssignmentFound() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getByRawmaterialId(testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findByRawmaterialId(testRawmaterialId);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns updated response when manufacturer assignment exists")
    void update_returnsUpdatedResponse_when_assignmentExists() {
        // Given
        UUID newCompanyId = UUID.randomUUID();
        UUID newSiteId = UUID.randomUUID();
        UpdateRawmaterialManufacturerRequest request =
                new UpdateRawmaterialManufacturerRequest(Optional.of(newCompanyId), Optional.of(newSiteId));
        RawmaterialManufacturer updatedEntity =
                RawmaterialManufacturer.builder().id(testId).rawmaterialId(testRawmaterialId)
                        .manufacturerCompanyId(newCompanyId).manufacturerSiteId(newSiteId).build();
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(RawmaterialManufacturer.class))).thenReturn(updatedEntity);

        // When
        RawmaterialManufacturerResponse result = service.update(testRawmaterialId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.manufacturerCompanyId()).isEqualTo(newCompanyId);
        assertThat(result.manufacturerSiteId()).isEqualTo(newSiteId);
        verify(repository).findByRawmaterialId(testRawmaterialId);
        verify(repository).save(any(RawmaterialManufacturer.class));
    }

    @Test
    @DisplayName("update with empty Optionals does not change existing values")
    void update_doesNotChangeValues_when_emptyOptionalsProvided() {
        // Given
        UpdateRawmaterialManufacturerRequest request =
                new UpdateRawmaterialManufacturerRequest(Optional.empty(), Optional.empty());
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(RawmaterialManufacturer.class))).thenReturn(testEntity);

        // When
        RawmaterialManufacturerResponse result = service.update(testRawmaterialId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.manufacturerCompanyId()).isEqualTo(testManufacturerCompanyId);
        verify(repository).findByRawmaterialId(testRawmaterialId);
        verify(repository).save(any(RawmaterialManufacturer.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when no manufacturer assigned")
    void update_throwsNotFoundException_when_noAssignmentFound() {
        // Given
        UpdateRawmaterialManufacturerRequest request =
                new UpdateRawmaterialManufacturerRequest(Optional.of(UUID.randomUUID()), Optional.empty());
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findByRawmaterialId(testRawmaterialId);
        verify(repository, never()).save(any());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when manufacturer assignment exists")
    void delete_succeeds_when_assignmentExists() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.of(testEntity));

        // When
        service.delete(testRawmaterialId);

        // Then
        verify(repository).findByRawmaterialId(testRawmaterialId);
        verify(repository).delete(testEntity);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when no manufacturer assigned")
    void delete_throwsNotFoundException_when_noAssignmentFound() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.delete(testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findByRawmaterialId(testRawmaterialId);
        verify(repository, never()).delete(any());
    }
}
