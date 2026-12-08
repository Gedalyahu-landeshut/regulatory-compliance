package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateProductTypeRequest;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRowRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.service.referencedata.RawMaterialReferenceDataService;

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

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialReferenceDataService Unit Tests")
class RawMaterialReferenceDataServiceTest {

    @Mock
    private ProductTypeRepository repository;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private RawmaterialBatchAnalysisRowRepository batchAnalysisRowRepository;

    @InjectMocks
    private RawMaterialReferenceDataService service;

    private UUID testId;
    private ProductType testEntity;
    private CreateProductTypeRequest validCreateRequest;
    private UpdateProductTypeRequest validUpdateRequest;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();

        testEntity = ProductType.builder().id(testId).name("Cream").build();
        testEntity.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setCreatedBy("sysadmin");
        testEntity.setModifiedBy("sysadmin");

        validCreateRequest = new CreateProductTypeRequest("Cream");
        validUpdateRequest = new UpdateProductTypeRequest(Optional.of("Updated Cream"), Optional.empty());
    }

    // Create tests
    @Test
    @DisplayName("Create saves product type when name not exists")
    void create_ProductType_savesProductType_when_nameNotExists() {
        // Given
        when(repository.existsByName("Cream")).thenReturn(false);
        when(repository.save(any(ProductType.class))).thenReturn(testEntity);

        // When
        ProductTypeResponse response = service.createProductType(validCreateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testId);
        assertThat(response.name()).isEqualTo("Cream");
        verify(repository).existsByName("Cream");
        verify(repository).save(any(ProductType.class));
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when name exists")
    void create_ProductType_throwsDuplicateException_when_nameExists() {
        // Given
        when(repository.existsByName("Cream")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.createProductType(validCreateRequest))
            .isInstanceOf(DuplicateResourceException.class);

        verify(repository).existsByName("Cream");
        verify(repository, never()).save(any());
    }

    // Find by ID tests
    @Test
    @DisplayName("FindById returns product type when exists")
    void findProductTypeById_returnsProductType_when_exists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        ProductTypeResponse response = service.findProductTypeById(testId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(testId);
        assertThat(response.name()).isEqualTo("Cream");
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("FindById throws ResourceNotFoundException when not exists")
    void findProductTypeById_throwsNotFoundException_when_notExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findProductTypeById(testId))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findById(testId);
    }

    // Find all tests
    @Test
    @DisplayName("FindAll returns paginated product types")
    void findAll_ProductType_returnsPaginatedProductTypes() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<ProductType> entityPage = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<ProductTypeResponse> response = service.findAllProductType(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().get(0).name()).isEqualTo("Cream");
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("FindAll returns empty page when no product types exist")
    void findAll_ProductType_returnsEmptyPage_when_noProductTypesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<ProductType> entityPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<ProductTypeResponse> response = service.findAllProductType(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
        assertThat(response.getTotalElements()).isZero();
        verify(repository).findAll(pageable);
    }

    // Update tests
    @Test
    @DisplayName("Update succeeds when product type exists and name is unique")
    void update_ProductType_succeeds_when_productTypeExistsAndNameUnique() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameAndIdNot("Updated Cream", testId)).thenReturn(false);

        ProductType updatedEntity = ProductType.builder()
            .id(testId)
            .name("Updated Cream")
            .build();
        updatedEntity.setCreatedDate(testEntity.getCreatedDate());
        updatedEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        updatedEntity.setCreatedBy(testEntity.getCreatedBy());
        updatedEntity.setModifiedBy("regaffairs");

        when(repository.saveAndFlush(any(ProductType.class))).thenReturn(updatedEntity);

        // When
        ProductTypeResponse response = service.updateProductType(testId, validUpdateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Updated Cream");
        verify(repository).findById(testId);
        verify(repository).existsByNameAndIdNot("Updated Cream", testId);
        verify(repository).saveAndFlush(any(ProductType.class));
    }

    @Test
    @DisplayName("Update throws ResourceNotFoundException when product type not exists")
    void update_ProductType_throwsNotFoundException_when_productTypeNotExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.updateProductType(testId, validUpdateRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Update throws DuplicateResourceException when name already exists")
    void update_ProductType_throwsDuplicateException_when_nameAlreadyExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByNameAndIdNot("Updated Cream", testId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.updateProductType(testId, validUpdateRequest))
            .isInstanceOf(DuplicateResourceException.class);

        verify(repository).findById(testId);
        verify(repository).existsByNameAndIdNot("Updated Cream", testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Update succeeds with empty optional fields")
    void update_ProductType_succeeds_with_emptyOptionalFields() {
        // Given
        UpdateProductTypeRequest emptyUpdateRequest = new UpdateProductTypeRequest(Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.saveAndFlush(any(ProductType.class))).thenReturn(testEntity);

        // When
        ProductTypeResponse response = service.updateProductType(testId, emptyUpdateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Cream");
        verify(repository).findById(testId);
        verify(repository).saveAndFlush(any(ProductType.class));
    }

    // Delete tests
    @Test
    @DisplayName("Delete succeeds when product type exists")
    void delete_ProductType_succeeds_when_productTypeExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(true);

        // When
        service.deleteProductType(testId);

        // Then
        verify(repository).existsById(testId);
        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when product type not exists")
    void delete_ProductType_throwsNotFoundException_when_productTypeNotExists() {
        // Given
        when(repository.existsById(testId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.deleteProductType(testId))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).existsById(testId);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Delete unit removes the unit when no recorded analysis pins it")
    void deleteUnit_removesUnit_when_notPinnedByAnAnalysisRow() {
        // Given
        UUID unitId = UUID.randomUUID();
        when(unitRepository.findById(unitId))
                .thenReturn(Optional.of(Unit.builder().id(unitId).code("kg").name("Kilogram").build()));
        when(batchAnalysisRowRepository.existsByUnitId(unitId)).thenReturn(false);

        // When
        service.deleteUnit(unitId);

        // Then
        verify(unitRepository).deleteById(unitId);
    }

    @Test
    @DisplayName("Delete unit throws ResourceInUse when a recorded analysis row pins it")
    void deleteUnit_throwsResourceInUse_when_pinnedByAnAnalysisRow() {
        // Given - fk_rm_batch_analysis_row_unit is ON DELETE RESTRICT (MP-689), so the delete must be refused here
        // rather than reaching the database and surfacing as an opaque 500.
        UUID unitId = UUID.randomUUID();
        when(unitRepository.findById(unitId))
                .thenReturn(Optional.of(Unit.builder().id(unitId).code("kg").name("Kilogram").build()));
        when(batchAnalysisRowRepository.existsByUnitId(unitId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.deleteUnit(unitId)).isInstanceOf(ResourceInUseException.class);

        verify(unitRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Delete unit throws ResourceNotFoundException when the unit does not exist")
    void deleteUnit_throwsNotFoundException_when_unitDoesNotExist() {
        // Given
        UUID unitId = UUID.randomUUID();
        when(unitRepository.findById(unitId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.deleteUnit(unitId)).isInstanceOf(ResourceNotFoundException.class);

        verify(unitRepository, never()).deleteById(any());
    }
}
