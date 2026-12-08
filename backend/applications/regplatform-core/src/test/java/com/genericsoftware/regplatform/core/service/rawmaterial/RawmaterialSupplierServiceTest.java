package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSupplier;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSupplierResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSupplierRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SupplierReferenceDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RawmaterialSupplierService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 3.1.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawmaterialSupplierService Unit Tests")
class RawmaterialSupplierServiceTest {

    @Mock
    private RawmaterialSupplierRepository repository;

    @Mock
    private SupplierReferenceDataRepository supplierRepository;

    @InjectMocks
    private RawmaterialSupplierService service;

    private UUID testId;
    private UUID testRawmaterialId;
    private UUID testSupplierId;
    private RawmaterialSupplier testEntity;
    private Supplier testSupplier;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testRawmaterialId = UUID.randomUUID();
        testSupplierId = UUID.randomUUID();

        // Create mock Supplier entity
        testSupplier = Supplier.builder().id(testSupplierId).code("SUP001").name("Test Supplier").build();

        testEntity = RawmaterialSupplier.builder().id(testId).rawmaterialId(testRawmaterialId)
                .supplierId(testSupplierId).supplier(testSupplier).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns RawmaterialSupplierResponse when association is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateRawmaterialSupplierRequest request =
                new CreateRawmaterialSupplierRequest(testRawmaterialId, testSupplierId);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(false);
        when(supplierRepository.findById(testSupplierId)).thenReturn(Optional.of(testSupplier));
        when(repository.save(any(RawmaterialSupplier.class))).thenReturn(testEntity);

        // When
        RawmaterialSupplierResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.supplierId()).isEqualTo(testSupplierId);
        verify(repository).existsByRawmaterialId(testRawmaterialId);
        verify(supplierRepository).findById(testSupplierId);
        verify(repository).save(any(RawmaterialSupplier.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when rawmaterial already has a supplier")
    void create_throwsDuplicateException_when_rawmaterialAlreadyHasSupplier() {
        // Given
        CreateRawmaterialSupplierRequest request =
                new CreateRawmaterialSupplierRequest(testRawmaterialId, testSupplierId);
        when(repository.existsByRawmaterialId(testRawmaterialId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByRawmaterialId(testRawmaterialId);
        verify(repository, never()).save(any());
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns RawmaterialSupplierResponse when association exists")
    void getById_returnsResponse_when_associationExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        RawmaterialSupplierResponse result = service.getById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.supplierId()).isEqualTo(testSupplierId);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when association not found")
    void getById_throwsNotFoundException_when_associationNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of RawmaterialSupplierResponse when associations exist")
    void getAll_returnsPage_when_associationsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawmaterialSupplier> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<RawmaterialSupplierResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no associations exist")
    void getAll_returnsEmptyPage_when_noAssociationsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawmaterialSupplier> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<RawmaterialSupplierResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Get By RawmaterialId Tests ====================

    @Test
    @DisplayName("getByRawmaterialId returns RawmaterialSupplierResponse when supplier exists for rawmaterial")
    void getByRawmaterialId_returnsResponse_when_supplierExists() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.of(testEntity));

        // When
        RawmaterialSupplierResponse result = service.getByRawmaterialId(testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.supplierId()).isEqualTo(testSupplierId);
        verify(repository).findByRawmaterialId(testRawmaterialId);
    }

    @Test
    @DisplayName("getByRawmaterialId throws ResourceNotFoundException when supplier not found for rawmaterial")
    void getByRawmaterialId_throwsNotFoundException_when_supplierNotFound() {
        // Given
        when(repository.findByRawmaterialId(testRawmaterialId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getByRawmaterialId(testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findByRawmaterialId(testRawmaterialId);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns RawmaterialSupplierResponse when association is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        UUID newSupplierId = UUID.randomUUID();
        UpdateRawmaterialSupplierRequest request = new UpdateRawmaterialSupplierRequest(Optional.of(newSupplierId));

        Supplier newSupplier = Supplier.builder().id(newSupplierId).code("SUP002").name("Updated Supplier").build();
        RawmaterialSupplier updatedEntity = RawmaterialSupplier.builder().id(testId).rawmaterialId(testRawmaterialId)
                .supplierId(newSupplierId).supplier(newSupplier).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(RawmaterialSupplier.class))).thenReturn(updatedEntity);

        // When
        RawmaterialSupplierResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.supplierId()).isEqualTo(newSupplierId);
        verify(repository).findById(testId);
        verify(repository).save(any(RawmaterialSupplier.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when association not found")
    void update_throwsNotFoundException_when_associationNotFound() {
        // Given
        UpdateRawmaterialSupplierRequest request = new UpdateRawmaterialSupplierRequest(Optional.of(UUID.randomUUID()));
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when association exists")
    void delete_succeeds_when_associationExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when association not found")
    void delete_throwsNotFoundException_when_associationNotFound() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
