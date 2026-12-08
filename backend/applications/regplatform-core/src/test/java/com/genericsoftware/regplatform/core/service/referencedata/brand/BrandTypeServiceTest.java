package com.genericsoftware.regplatform.core.service.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.BrandTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.UpdateBrandTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandTypeRepository;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("BrandTypeService Unit Tests")
class BrandTypeServiceTest {

    @Mock
    private BrandTypeRepository repository;

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandTypeService service;

    private UUID id;
    private BrandType entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = BrandType.builder().id(id).name("External Client").active(true).build();
    }

    @Test
    @DisplayName("create returns response when name is unique")
    void create_success() {
        when(repository.existsByNameIgnoreCase("External Client")).thenReturn(false);
        when(repository.save(any(BrandType.class))).thenReturn(entity);

        BrandTypeResponse response = service.create(new CreateBrandTypeRequest("External Client"));

        assertThat(response.name()).isEqualTo("External Client");
        verify(repository).save(any(BrandType.class));
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("External Client")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateBrandTypeRequest("External Client")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findById returns response when present")
    void findById_present() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        assertThat(service.findById(id).name()).isEqualTo("External Client");
    }

    @Test
    @DisplayName("findById throws when missing")
    void findById_missing() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_duplicate() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("Internal", id)).thenReturn(true);

        assertThatThrownBy(
                () -> service.update(id, new UpdateBrandTypeRequest(Optional.of("Internal"), Optional.empty())))
                        .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete rejects when in use")
    void delete_inUse() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(brandRepository.existsByBrandType_Id(id)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes unused brand type")
    void delete_success() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(brandRepository.existsByBrandType_Id(id)).thenReturn(false);

        service.delete(id);

        verify(repository).deleteById(id);
    }
}
