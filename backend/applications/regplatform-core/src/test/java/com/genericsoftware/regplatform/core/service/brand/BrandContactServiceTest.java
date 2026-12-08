package com.genericsoftware.regplatform.core.service.brand;

import com.genericsoftware.regplatform.core.domain.brand.BrandContact;
import com.genericsoftware.regplatform.core.dto.brand.BrandContactResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandContactRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandContactRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.brand.BrandContactRepository;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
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
@DisplayName("BrandContactService Unit Tests")
class BrandContactServiceTest {

    @Mock
    private BrandContactRepository contactRepository;

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandContactService service;

    private UUID brandId;
    private UUID otherBrandId;
    private UUID contactId;

    @BeforeEach
    void setUp() {
        brandId = UUID.randomUUID();
        otherBrandId = UUID.randomUUID();
        contactId = UUID.randomUUID();
    }

    @Test
    @DisplayName("create throws when brand is missing")
    void create_brandMissing() {
        when(brandRepository.existsById(brandId)).thenReturn(false);

        CreateBrandContactRequest req = new CreateBrandContactRequest("Anna", "Smith", null, null, null);
        assertThatThrownBy(() -> service.create(brandId, req)).isInstanceOf(ResourceNotFoundException.class);
        verify(contactRepository, never()).save(any());
    }

    @Test
    @DisplayName("create persists contact scoped to brand")
    void create_success() {
        when(brandRepository.existsById(brandId)).thenReturn(true);
        BrandContact saved = BrandContact.builder().id(contactId).brandId(brandId).firstName("Anna").lastName("Smith")
                .build();
        when(contactRepository.save(any(BrandContact.class))).thenReturn(saved);

        BrandContactResponse response = service
                .create(brandId, new CreateBrandContactRequest("Anna", "Smith", null, null, null));

        assertThat(response.brandId()).isEqualTo(brandId);
        assertThat(response.lastName()).isEqualTo("Smith");
    }

    @Test
    @DisplayName("update throws 404 when contact belongs to a different brand")
    void update_wrongBrand() {
        BrandContact wrongBrandContact =
                BrandContact.builder().id(contactId).brandId(otherBrandId).firstName("A").lastName("B").build();
        when(brandRepository.existsById(brandId)).thenReturn(true);
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(wrongBrandContact));

        UpdateBrandContactRequest req = new UpdateBrandContactRequest(Optional.of("Z"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
        assertThatThrownBy(() -> service.update(brandId, contactId, req)).isInstanceOf(ResourceNotFoundException.class);
        verify(contactRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete throws 404 when contact is for a different brand")
    void delete_wrongBrand() {
        BrandContact wrongBrandContact =
                BrandContact.builder().id(contactId).brandId(otherBrandId).firstName("A").lastName("B").build();
        when(brandRepository.existsById(brandId)).thenReturn(true);
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(wrongBrandContact));

        assertThatThrownBy(() -> service.delete(brandId, contactId)).isInstanceOf(ResourceNotFoundException.class);
        verify(contactRepository, never()).delete(any());
    }

    @Test
    @DisplayName("delete removes contact when it belongs to the given brand")
    void delete_success() {
        BrandContact ownContact =
                BrandContact.builder().id(contactId).brandId(brandId).firstName("A").lastName("B").build();
        when(brandRepository.existsById(brandId)).thenReturn(true);
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(ownContact));

        service.delete(brandId, contactId);

        verify(contactRepository).delete(ownContact);
    }
}
