package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.PackagingType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingUpdateRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteOfferRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePriceBracketRepository;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.PackagingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("PackagingService")
class PackagingServiceTest {

    @Mock
    private RawmaterialSitePackagingRepository packagingRepository;

    @Mock
    private RawmaterialSiteOfferRepository offerRepository;

    @Mock
    private RawmaterialSitePriceBracketRepository bracketRepository;

    @Mock
    private PackagingTypeService packagingTypeService;

    @InjectMocks
    private PackagingService service;

    private final UUID siteId = UUID.randomUUID();
    private final UUID offerId = UUID.randomUUID();
    private final UUID packagingId = UUID.randomUUID();
    private final UUID packagingTypeId = UUID.randomUUID();
    private final BigDecimal packSize = new BigDecimal("25");

    private RawmaterialSiteOffer offer;
    private PackagingType activePackagingType;

    @BeforeEach
    void setUp() {
        offer = RawmaterialSiteOffer.builder().id(offerId).rawmaterialSiteId(siteId).currencyCode("EUR")
                .priceUnitId(UUID.randomUUID()).build();

        activePackagingType =
                PackagingType.builder().id(packagingTypeId).code("DRUM").label("Drum").active(true).build();

        when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.of(offer));
        when(packagingTypeService.getEntityOrThrow(packagingTypeId)).thenReturn(activePackagingType);
        when(packagingRepository.save(any())).thenAnswer(inv -> {
            RawmaterialSitePackaging p = inv.getArgument(0);
            if (p.getId() == null)
                p.setId(packagingId);
            return p;
        });
        when(packagingRepository.findById(packagingId)).thenReturn(Optional.of(existingPackaging()));
        when(bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId)).thenReturn(List.of());
    }

    // -------------------------------------------------------------------------
    // create
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("valid request with active packaging type → succeeds")
        void validRequest_succeeds() {
            PackagingCreateRequest req = new PackagingCreateRequest(packagingTypeId, packSize, UUID.randomUUID());

            assertThatCode(() -> service.create(siteId, req)).doesNotThrowAnyException();

            verify(packagingRepository).save(any(RawmaterialSitePackaging.class));
        }

        @Test
        @DisplayName("no offer for site → throws ResourceNotFoundException")
        void noOfferForSite_throws() {
            when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.empty());

            PackagingCreateRequest req = new PackagingCreateRequest(packagingTypeId, packSize, UUID.randomUUID());

            assertThatThrownBy(() -> service.create(siteId, req))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(packagingRepository, never()).save(any());
        }

        @Test
        @DisplayName("inactive packaging type → throws BusinessRuleException")
        void inactivePackagingType_throws() {
            activePackagingType.setActive(false);

            PackagingCreateRequest req = new PackagingCreateRequest(packagingTypeId, packSize, UUID.randomUUID());

            assertThatThrownBy(() -> service.create(siteId, req)).isInstanceOf(BusinessRuleException.class);

            verify(packagingRepository, never()).save(any());
        }
    }

    // -------------------------------------------------------------------------
    // update — pack size change re-validates brackets
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("update — pack size change re-validates brackets")
    class Update {

        @Test
        @DisplayName("pack size unchanged → no bracket re-validation")
        void packSizeUnchanged_noBracketValidation() {
            PackagingUpdateRequest req =
                    new PackagingUpdateRequest(Optional.empty(), Optional.empty(), Optional.empty());

            assertThatCode(() -> service.update(packagingId, req)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("pack size changes, all brackets are multiples of new size → succeeds")
        void packSizeChanges_bracketsAreMultiples_succeeds() {
            // Current pack size 25, new pack size 10 — brackets with qtyFrom=10, qtyTo=20 are multiples of 10
            RawmaterialSitePriceBracket bracket = bracket(new BigDecimal("10"), new BigDecimal("20"));
            when(bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId)).thenReturn(List.of(bracket));

            PackagingUpdateRequest req =
                    new PackagingUpdateRequest(Optional.empty(), Optional.of(new BigDecimal("10")), Optional.empty());

            assertThatCode(() -> service.update(packagingId, req)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("pack size changes, bracket qty is not a multiple → throws BusinessRuleException")
        void packSizeChanges_bracketNotMultiple_throws() {
            // New pack size 30, but bracket qtyFrom=25 is not a multiple of 30
            RawmaterialSitePriceBracket bracket = bracket(new BigDecimal("25"), new BigDecimal("50"));
            when(bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId)).thenReturn(List.of(bracket));

            PackagingUpdateRequest req =
                    new PackagingUpdateRequest(Optional.empty(), Optional.of(new BigDecimal("30")), Optional.empty());

            assertThatThrownBy(() -> service.update(packagingId, req)).isInstanceOf(BusinessRuleException.class);
        }

        @Test
        @DisplayName("packaging not found → throws ResourceNotFoundException")
        void packagingNotFound_throws() {
            when(packagingRepository.findById(packagingId)).thenReturn(Optional.empty());

            PackagingUpdateRequest req = new PackagingUpdateRequest(Optional.empty(), Optional.empty(), Optional.empty());

            assertThatThrownBy(() -> service.update(packagingId, req))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // -------------------------------------------------------------------------
    // delete
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("packaging exists → deletes successfully")
        void packagingExists_deletes() {
            when(packagingRepository.existsById(packagingId)).thenReturn(true);

            assertThatCode(() -> service.delete(packagingId)).doesNotThrowAnyException();

            verify(packagingRepository).deleteById(packagingId);
        }

        @Test
        @DisplayName("packaging not found → throws ResourceNotFoundException")
        void packagingNotFound_throws() {
            when(packagingRepository.existsById(packagingId)).thenReturn(false);

            assertThatThrownBy(() -> service.delete(packagingId))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(packagingRepository, never()).deleteById(any());
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private RawmaterialSitePackaging existingPackaging() {
        return RawmaterialSitePackaging.builder().id(packagingId).offerId(offerId).packagingTypeId(packagingTypeId)
                .packSize(packSize).packSizeUnitId(UUID.randomUUID()).build();
    }

    private RawmaterialSitePriceBracket bracket(BigDecimal from, BigDecimal to) {
        return RawmaterialSitePriceBracket.builder().id(UUID.randomUUID()).packagingId(packagingId).qtyFrom(from)
                .qtyTo(to).price(BigDecimal.TEN).build();
    }
}
