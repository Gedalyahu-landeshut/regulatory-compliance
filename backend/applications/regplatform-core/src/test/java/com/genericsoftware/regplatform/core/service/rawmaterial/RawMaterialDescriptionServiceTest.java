package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialDescriptionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialDescriptionRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialDescriptionService Unit Tests")
class RawMaterialDescriptionServiceTest {

    @Mock
    private RawMaterialDescriptionRepository repository;

    @Mock
    private ProductTypeRepository productTypeRepository;

    @Mock
    private RawMaterialService rawMaterialService;

    @InjectMocks
    private RawMaterialDescriptionService service;

    private UUID rawMaterialId;
    private UUID productTypeId;
    private RawMaterialDescription testEntity;
    private ProductType testProductType;
    private CreateRawMaterialDescriptionRequest validCreateRequest;
    private UpdateRawMaterialDescriptionRequest validUpdateRequest;

    @BeforeEach
    void setUp() {
        rawMaterialId = UUID.randomUUID();
        productTypeId = UUID.randomUUID();

        testProductType = ProductType.builder().id(productTypeId).name("Cream").build();
        testProductType.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testProductType.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testProductType.setCreatedBy("sysadmin");
        testProductType.setModifiedBy("sysadmin");

        testEntity = RawMaterialDescription.builder().rawMaterialId(rawMaterialId).description("Product description")
                .productType(testProductType).launchDate(LocalDate.of(2025, 1, 1)).build();
        testEntity.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        testEntity.setCreatedBy("sysadmin");
        testEntity.setModifiedBy("sysadmin");

        validCreateRequest =
                new CreateRawMaterialDescriptionRequest("Product description", productTypeId, LocalDate.of(2025, 1, 1));

        validUpdateRequest = new UpdateRawMaterialDescriptionRequest(Optional.of("Updated description"),
                Optional.empty(), Optional.empty());
    }

    // Create tests
    @Test
    @DisplayName("Create saves description when raw material exists and no description exists")
    void create_savesDescription_when_rawMaterialExistsAndNoDescriptionExists() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(repository.existsByRawMaterialId(rawMaterialId)).thenReturn(false);
        when(productTypeRepository.findById(productTypeId)).thenReturn(Optional.of(testProductType));
        when(repository.save(any(RawMaterialDescription.class))).thenReturn(testEntity);

        // When
        RawMaterialDescriptionResponse response = service.create(rawMaterialId, validCreateRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(rawMaterialId);
        assertThat(response.description()).isEqualTo("Product description");
        assertThat(response.productTypeId()).isEqualTo(productTypeId);
        verify(rawMaterialService).findById(rawMaterialId);
        verify(repository).existsByRawMaterialId(rawMaterialId);
        verify(productTypeRepository).findById(productTypeId);
        verify(repository).save(any(RawMaterialDescription.class));
    }

    @Test
    @DisplayName("Create throws DuplicateResourceException when description already exists")
    void create_throwsDuplicateException_when_descriptionAlreadyExists() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(repository.existsByRawMaterialId(rawMaterialId)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> service.create(rawMaterialId, validCreateRequest))
            .isInstanceOf(DuplicateResourceException.class);

        verify(rawMaterialService).findById(rawMaterialId);
        verify(repository).existsByRawMaterialId(rawMaterialId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when raw material not exists")
    void create_throwsNotFoundException_when_rawMaterialNotExists() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenThrow(
            new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId)
        );

        // When/Then
        assertThatThrownBy(() -> service.create(rawMaterialId, validCreateRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(rawMaterialService).findById(rawMaterialId);
        verify(repository, never()).existsByRawMaterialId(any());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Create throws ResourceNotFoundException when product type not exists")
    void create_throwsNotFoundException_when_productTypeNotExists() {
        // Given
        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(repository.existsByRawMaterialId(rawMaterialId)).thenReturn(false);
        when(productTypeRepository.findById(productTypeId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.create(rawMaterialId, validCreateRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Create saves description when no product type provided")
    void create_savesDescription_when_noProductTypeProvided() {
        // Given
        CreateRawMaterialDescriptionRequest requestWithoutProductType =
                new CreateRawMaterialDescriptionRequest("Product description", null, LocalDate.of(2025, 1, 1));

        RawMaterialDescription entityWithoutProductType = RawMaterialDescription.builder().rawMaterialId(rawMaterialId)
                .description("Product description").launchDate(LocalDate.of(2025, 1, 1)).build();
        entityWithoutProductType.setCreatedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        entityWithoutProductType.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        entityWithoutProductType.setCreatedBy("sysadmin");
        entityWithoutProductType.setModifiedBy("sysadmin");

        when(rawMaterialService.findById(rawMaterialId)).thenReturn(null);
        when(repository.existsByRawMaterialId(rawMaterialId)).thenReturn(false);
        when(repository.save(any(RawMaterialDescription.class))).thenReturn(entityWithoutProductType);

        // When
        RawMaterialDescriptionResponse response = service.create(rawMaterialId, requestWithoutProductType);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(rawMaterialId);
        assertThat(response.productTypeId()).isNull();
        verify(productTypeRepository, never()).findById(any());
        verify(repository).save(any(RawMaterialDescription.class));
    }

    // Find by raw material ID tests
    @Test
    @DisplayName("FindByRawMaterialId returns description when exists")
    void findByRawMaterialId_returnsDescription_when_exists() {
        // Given
        when(repository.findById(rawMaterialId)).thenReturn(Optional.of(testEntity));

        // When
        RawMaterialDescriptionResponse response = service.findByRawMaterialId(rawMaterialId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(rawMaterialId);
        assertThat(response.description()).isEqualTo("Product description");
        verify(repository).findById(rawMaterialId);
    }

    @Test
    @DisplayName("FindByRawMaterialId throws ResourceNotFoundException when description not exists")
    void findByRawMaterialId_throwsNotFoundException_when_descriptionNotExists() {
        // Given
        when(repository.findById(rawMaterialId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.findByRawMaterialId(rawMaterialId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("exception.description.not.found");

        verify(repository).findById(rawMaterialId);
    }

    // Update tests
    @Test
    @DisplayName("Update succeeds when description exists and product type is valid")
    void update_succeeds_when_descriptionExistsAndProductTypeIsValid() {
        // Given
        ProductType newProductType = ProductType.builder().id(UUID.randomUUID()).name("New Product Type").build();

        when(repository.findById(rawMaterialId)).thenReturn(Optional.of(testEntity));
        when(productTypeRepository.findById(any(UUID.class))).thenReturn(Optional.of(newProductType));

        RawMaterialDescription updatedEntity =
                RawMaterialDescription.builder().rawMaterialId(rawMaterialId).description("Updated description")
                        .productType(newProductType).launchDate(LocalDate.of(2025, 1, 1)).build();
        updatedEntity.setCreatedDate(testEntity.getCreatedDate());
        updatedEntity.setModifiedDate(ZonedDateTime.now(ZoneId.of("UTC")));
        updatedEntity.setCreatedBy(testEntity.getCreatedBy());
        updatedEntity.setModifiedBy("regaffairs");

        when(repository.saveAndFlush(any(RawMaterialDescription.class))).thenReturn(updatedEntity);

        UpdateRawMaterialDescriptionRequest updateWithProductType = new UpdateRawMaterialDescriptionRequest(
                Optional.of("Updated description"), Optional.of(newProductType.getId()), Optional.empty());

        // When
        RawMaterialDescriptionResponse response = service.update(rawMaterialId, updateWithProductType);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.description()).isEqualTo("Updated description");
        verify(repository).findById(rawMaterialId);
        verify(productTypeRepository).findById(any(UUID.class));
        verify(repository).saveAndFlush(any(RawMaterialDescription.class));
    }

    @Test
    @DisplayName("Update throws ResourceNotFoundException when description not exists")
    void update_throwsNotFoundException_when_descriptionNotExists() {
        // Given
        when(repository.findById(rawMaterialId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(rawMaterialId, validUpdateRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).findById(rawMaterialId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Update throws ResourceNotFoundException when product type not exists")
    void update_throwsNotFoundException_when_productTypeNotExists() {
        // Given
        UUID newProductTypeId = UUID.randomUUID();
        UpdateRawMaterialDescriptionRequest updateWithProductType = new UpdateRawMaterialDescriptionRequest(
                Optional.empty(), Optional.of(newProductTypeId), Optional.empty());

        when(repository.findById(rawMaterialId)).thenReturn(Optional.of(testEntity));
        when(productTypeRepository.findById(newProductTypeId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> service.update(rawMaterialId, updateWithProductType))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Update succeeds with partial fields")
    void update_succeeds_with_partialFields() {
        // Given
        when(repository.findById(rawMaterialId)).thenReturn(Optional.of(testEntity));
        when(repository.saveAndFlush(any(RawMaterialDescription.class))).thenReturn(testEntity);

        // When
        RawMaterialDescriptionResponse response = service.update(rawMaterialId, validUpdateRequest);

        // Then
        assertThat(response).isNotNull();
        verify(repository).findById(rawMaterialId);
        verify(repository).saveAndFlush(any(RawMaterialDescription.class));
    }

    // Delete tests
    @Test
    @DisplayName("Delete succeeds when description exists")
    void delete_succeeds_when_descriptionExists() {
        // Given
        when(repository.existsById(rawMaterialId)).thenReturn(true);

        // When
        service.delete(rawMaterialId);

        // Then
        verify(repository).existsById(rawMaterialId);
        verify(repository).deleteById(rawMaterialId);
    }

    @Test
    @DisplayName("Delete throws ResourceNotFoundException when description not exists")
    void delete_throwsNotFoundException_when_descriptionNotExists() {
        // Given
        when(repository.existsById(rawMaterialId)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> service.delete(rawMaterialId))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(repository).existsById(rawMaterialId);
        verify(repository, never()).deleteById(any());
    }
}
