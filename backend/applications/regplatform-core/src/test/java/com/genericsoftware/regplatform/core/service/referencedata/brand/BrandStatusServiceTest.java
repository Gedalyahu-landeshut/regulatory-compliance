package com.genericsoftware.regplatform.core.service.referencedata.brand;

import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.brand.CreateBrandStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BrandStatusService Unit Tests")
class BrandStatusServiceTest {

    @Mock
    private BrandStatusRepository repository;

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandStatusService service;

    private UUID id;
    private BrandStatus entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = BrandStatus.builder().id(id).name("Active").active(true).build();
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("Active")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new CreateBrandStatusRequest("Active")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete rejects when in use")
    void delete_inUse() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(brandRepository.existsByBrandStatus_Id(id)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes unused brand status")
    void delete_success() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(brandRepository.existsByBrandStatus_Id(id)).thenReturn(false);
        service.delete(id);
        verify(repository).deleteById(id);
    }
}
