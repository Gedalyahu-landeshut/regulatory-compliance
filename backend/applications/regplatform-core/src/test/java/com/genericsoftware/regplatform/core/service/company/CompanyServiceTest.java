package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import com.genericsoftware.regplatform.core.dto.company.CompanyResponse;
import com.genericsoftware.regplatform.core.dto.company.CompanySearchCriteria;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.company.CompanyTypeRepository;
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
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CompanyService.
 *
 * <p>
 * Tests CRUD operations, search, duplicate validation, and subsidiary resolution.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CompanyService Unit Tests")
class CompanyServiceTest {

    @Mock
    private CompanyRepository repository;

    @Mock
    private CompanyTypeRepository companyTypeRepository;

    @InjectMocks
    private CompanyService service;

    private UUID testId;
    private UUID parentId;
    private UUID manufacturerTypeId;
    private UUID supplierTypeId;
    private String testName;
    private CompanyType manufacturerType;
    private CompanyType supplierType;
    private Company testEntity;
    private Company parentEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        parentId = UUID.randomUUID();
        manufacturerTypeId = UUID.randomUUID();
        supplierTypeId = UUID.randomUUID();
        testName = "Acme Corp";
        manufacturerType = CompanyType.builder().id(manufacturerTypeId).name("Manufacturer").active(true).build();
        supplierType = CompanyType.builder().id(supplierTypeId).name("Supplier").active(true).build();
        testEntity = Company.builder().id(testId).name(testName).isSubsidiary(false)
                .companyTypes(Set.of(manufacturerType)).build();
        parentEntity = Company.builder().id(parentId).name("Parent Corp").isSubsidiary(false)
                .companyTypes(Set.of(manufacturerType)).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns CompanyResponse when company is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateCompanyRequest request = new CreateCompanyRequest(testName, null, null, null, null, false, null,
                Set.of(manufacturerTypeId), null);
        when(repository.existsByNameIgnoreCase(testName)).thenReturn(false);
        when(companyTypeRepository.findAllById(any())).thenReturn(List.of(manufacturerType));
        when(repository.save(any(Company.class))).thenReturn(testEntity);

        // When
        CompanyResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(testName);
        assertThat(result.companyTypes()).hasSize(1);
        assertThat(result.companyTypes().get(0).name()).isEqualTo("Manufacturer");
        verify(repository).existsByNameIgnoreCase(testName);
        verify(repository).save(any(Company.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when company name already exists")
    void create_throwsDuplicateException_when_nameExists() {
        // Given
        CreateCompanyRequest request = new CreateCompanyRequest(testName, null, null, null, null, false, null,
                Set.of(manufacturerTypeId), null);
        when(repository.existsByNameIgnoreCase(testName)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByNameIgnoreCase(testName);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when company code already exists")
    void create_throwsDuplicateException_when_codeExists() {
        // Given
        String code = "ACME-001";
        CreateCompanyRequest request = new CreateCompanyRequest(testName, null, null, null, code, false, null,
                Set.of(manufacturerTypeId), null);
        when(repository.existsByNameIgnoreCase(testName)).thenReturn(false);
        when(repository.existsByCompanyCode(code)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when company type ID not found")
    void create_throwsNotFoundException_when_typeNotFound() {
        // Given
        UUID unknownTypeId = UUID.randomUUID();
        CreateCompanyRequest request =
                new CreateCompanyRequest(testName, null, null, null, null, false, null, Set.of(unknownTypeId), null);
        when(repository.existsByNameIgnoreCase(testName)).thenReturn(false);
        when(companyTypeRepository.findAllById(any())).thenReturn(List.of());

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create resolves parent name when company is a subsidiary")
    void create_resolvesParentName_when_isSubsidiary() {
        // Given
        Company subsidiaryEntity = Company.builder().id(testId).name(testName).isSubsidiary(true)
                .subsidiaryOfId(parentId).companyTypes(Set.of(supplierType)).build();
        CreateCompanyRequest request = new CreateCompanyRequest(testName, null, null, null, null, true, parentId,
                Set.of(supplierTypeId), null);
        when(repository.existsByNameIgnoreCase(testName)).thenReturn(false);
        when(repository.findById(parentId)).thenReturn(Optional.of(parentEntity));
        when(companyTypeRepository.findAllById(any())).thenReturn(List.of(supplierType));
        when(repository.save(any(Company.class))).thenReturn(subsidiaryEntity);

        // When
        CompanyResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.subsidiaryOfName()).isEqualTo("Parent Corp");
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when subsidiary parent does not exist")
    void create_throwsNotFoundException_when_parentNotFound() {
        // Given
        CreateCompanyRequest request = new CreateCompanyRequest(testName, null, null, null, null, true, parentId,
                Set.of(manufacturerTypeId), null);
        when(repository.existsByNameIgnoreCase(testName)).thenReturn(false);
        when(repository.findById(parentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    // ==================== Find By ID Tests ====================

    @Test
    @DisplayName("findById returns CompanyResponse when company exists")
    void findById_returnsResponse_when_companyExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        CompanyResponse result = service.findById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when company not found")
    void findById_throwsNotFoundException_when_companyNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    // ==================== Search Tests ====================

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("search returns Page of CompanyResponse")
    void search_returnsPage_when_companiesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Company> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        CompanySearchCriteria criteria =
                new CompanySearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // When
        Page<CompanyResponse> result = service.search(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns CompanyResponse when company is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedName = "Acme Corp Updated";
        UpdateCompanyRequest request = new UpdateCompanyRequest(Optional.of(updatedName), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
        Company updatedEntity = Company.builder().id(testId).name(updatedName).isSubsidiary(false)
                .companyTypes(Set.of(manufacturerType)).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameIgnoreCaseAndIdNot(updatedName, testId)).thenReturn(false);
        when(repository.save(any(Company.class))).thenReturn(updatedEntity);

        // When
        CompanyResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(updatedName);
        verify(repository).findById(testId);
        verify(repository).save(any(Company.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when company not found")
    void update_throwsNotFoundException_when_companyNotFound() {
        // Given
        UpdateCompanyRequest request = new UpdateCompanyRequest(Optional.of("Updated"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when new name already exists")
    void update_throwsDuplicateException_when_newNameExists() {
        // Given
        String newName = "Existing Corp";
        UpdateCompanyRequest request = new UpdateCompanyRequest(Optional.of(newName), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameIgnoreCaseAndIdNot(newName, testId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update prevents company from being its own subsidiary")
    void update_throwsException_when_selfSubsidiary() {
        // Given
        UpdateCompanyRequest request = new UpdateCompanyRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(testId), Optional.empty(),
                Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update sets active flag when provided")
    void update_setsActive_when_activeProvided() {
        // Given
        UpdateCompanyRequest request = new UpdateCompanyRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(false));
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CompanyResponse result = service.update(testId, request);

        // Then
        assertThat(result.active()).isFalse();
        assertThat(testEntity.getActive()).isFalse();
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("search applies active filter when provided")
    void search_appliesActiveFilter_when_activeProvided() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Company> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        CompanySearchCriteria criteria =
                new CompanySearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(true));
        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // When
        Page<CompanyResponse> result = service.search(criteria, pageable);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(repository).findAll(any(Specification.class), eq(pageable));
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when company exists")
    void delete_succeeds_when_companyExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.delete(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when company not found")
    void delete_throwsNotFoundException_when_companyNotFound() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }
}
