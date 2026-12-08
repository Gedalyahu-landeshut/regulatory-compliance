package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSupplierRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SupplierResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSupplierRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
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
 * Unit tests for SupplierService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 3.1.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SupplierService Unit Tests")
class SupplierServiceTest {

    @Mock
    private SupplierReferenceDataRepository repository;

    @InjectMocks
    private SupplierService service;

    private UUID testId;
    private String testCode;
    private String testName;
    private Supplier testEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testCode = "SUP001";
        testName = "Acme Chemicals";
        testEntity = Supplier.builder().id(testId).code(testCode).name(testName).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns SupplierResponse when supplier is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateSupplierRequest request = new CreateSupplierRequest(testCode, testName);
        when(repository.existsByCode(testCode)).thenReturn(false);
        when(repository.save(any(Supplier.class))).thenReturn(testEntity);

        // When
        SupplierResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo(testCode);
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).existsByCode(testCode);
        verify(repository).save(any(Supplier.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when supplier code already exists")
    void create_throwsDuplicateException_when_supplierCodeExists() {
        // Given
        CreateSupplierRequest request = new CreateSupplierRequest(testCode, testName);
        when(repository.existsByCode(testCode)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByCode(testCode);
        verify(repository, never()).save(any());
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns SupplierResponse when supplier exists")
    void getById_returnsResponse_when_supplierExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        SupplierResponse result = service.getById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.code()).isEqualTo(testCode);
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when supplier not found")
    void getById_throwsNotFoundException_when_supplierNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of SupplierResponse when suppliers exist")
    void getAll_returnsPage_when_suppliersExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Supplier> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<SupplierResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no suppliers exist")
    void getAll_returnsEmptyPage_when_noSuppliersExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Supplier> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<SupplierResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns SupplierResponse when supplier is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedCode = "SUP002";
        String updatedName = "Beta Chemicals";
        UpdateSupplierRequest request = new UpdateSupplierRequest(Optional.of(updatedCode), Optional.of(updatedName));
        Supplier updatedEntity = Supplier.builder().id(testId).code(updatedCode).name(updatedName).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByCodeAndIdNot(updatedCode, testId)).thenReturn(false);
        when(repository.save(any(Supplier.class))).thenReturn(updatedEntity);

        // When
        SupplierResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo(updatedCode);
        assertThat(result.name()).isEqualTo(updatedName);
        verify(repository).findById(testId);
        verify(repository).existsByCodeAndIdNot(updatedCode, testId);
        verify(repository).save(any(Supplier.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when supplier not found")
    void update_throwsNotFoundException_when_supplierNotFound() {
        // Given
        UpdateSupplierRequest request = new UpdateSupplierRequest(Optional.of("UPDATED"), Optional.of("Updated"));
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
        String newCode = "SUP002";
        UpdateSupplierRequest request = new UpdateSupplierRequest(Optional.of(newCode), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByCodeAndIdNot(newCode, testId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).findById(testId);
        verify(repository).existsByCodeAndIdNot(newCode, testId);
        verify(repository, never()).save(any());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when supplier exists")
    void delete_succeeds_when_supplierExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when supplier not found")
    void delete_throwsNotFoundException_when_supplierNotFound() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
