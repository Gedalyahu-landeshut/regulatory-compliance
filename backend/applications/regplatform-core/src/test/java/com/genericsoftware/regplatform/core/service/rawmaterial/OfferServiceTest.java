package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.offer.OfferUpdateRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.OfferMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteOfferRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OfferService")
class OfferServiceTest {

    @Mock
    private RawmaterialSiteOfferRepository offerRepository;

    @Mock
    private RawmaterialSiteRepository siteRepository;

    @Mock
    private RawmaterialSitePackagingRepository packagingRepository;

    @InjectMocks
    private OfferService service;

    private final UUID siteId = UUID.randomUUID();
    private final UUID offerId = UUID.randomUUID();

    private final OfferCreateRequest createRequest =
            new OfferCreateRequest("EUR", UUID.randomUUID(), 15, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

    @BeforeEach
    void setUp() {
        when(siteRepository.existsById(siteId)).thenReturn(true);
        when(offerRepository.save(any())).thenAnswer(inv -> {
            RawmaterialSiteOffer o = inv.getArgument(0);
            if (o.getId() == null) {
                o.setId(offerId);
            }
            return o;
        });
        when(offerRepository.findById(offerId)).thenAnswer(inv -> {
            RawmaterialSiteOffer o = OfferMapper.toEntity(createRequest, siteId);
            o.setId(offerId);
            return Optional.of(o);
        });
    }

    // -------------------------------------------------------------------------
    // createOrUpdate — upsert logic
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("createOrUpdate — upsert logic")
    class CreateOrUpdate {

        @Test
        @DisplayName("no existing offer → creates a new one")
        void noExistingOffer_createsNew() {
            when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.empty());

            assertThatCode(() -> service.createOrUpdate(siteId, createRequest)).doesNotThrowAnyException();

            verify(offerRepository).save(any(RawmaterialSiteOffer.class));
        }

        @Test
        @DisplayName("existing offer → updates in-place, does not create duplicate")
        void existingOffer_updatesInPlace() {
            RawmaterialSiteOffer existing = existingOffer();
            when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.of(existing));

            assertThatCode(() -> service.createOrUpdate(siteId, createRequest)).doesNotThrowAnyException();

            verify(offerRepository).save(existing);
        }

        @Test
        @DisplayName("site does not exist → throws ResourceNotFoundException")
        void siteNotFound_throws() {
            when(siteRepository.existsById(siteId)).thenReturn(false);

            assertThatThrownBy(() -> service.createOrUpdate(siteId, createRequest))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(offerRepository, never()).save(any());
        }
    }

    // -------------------------------------------------------------------------
    // update — partial update
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("update — partial update")
    class Update {

        @Test
        @DisplayName("offer exists → updates and returns response")
        void offerExists_updatesSuccessfully() {
            RawmaterialSiteOffer existing = existingOffer();
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existing));

            OfferUpdateRequest req = new OfferUpdateRequest(Optional.of("USD"), Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.empty());

            assertThatCode(() -> service.update(offerId, req)).doesNotThrowAnyException();

            verify(offerRepository).save(existing);
        }

        @Test
        @DisplayName("offer not found → throws ResourceNotFoundException")
        void offerNotFound_throws() {
            when(offerRepository.findById(offerId)).thenReturn(Optional.empty());

            OfferUpdateRequest req = new OfferUpdateRequest(
                    Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

            assertThatThrownBy(() -> service.update(offerId, req))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // -------------------------------------------------------------------------
    // Price-unit cascade onto packagings
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("price unit cascade — packagings follow the offer")
    class PriceUnitCascade {

        private RawmaterialSitePackaging packaging(UUID unitId) {
            return RawmaterialSitePackaging.builder().id(UUID.randomUUID()).offerId(offerId)
                    .packagingTypeId(UUID.randomUUID()).packSize(new BigDecimal("10")).packSizeUnitId(unitId).build();
        }

        @Test
        @DisplayName("price unit changed → every packaging is re-pointed at the new unit")
        void priceUnitChanged_repointsPackagings() {
            RawmaterialSiteOffer existing = existingOffer();
            UUID oldUnitId = existing.getPriceUnitId();
            UUID newUnitId = UUID.randomUUID();
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existing));

            RawmaterialSitePackaging first = packaging(oldUnitId);
            RawmaterialSitePackaging second = packaging(oldUnitId);
            when(packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId)).thenReturn(List.of(first, second));

            OfferUpdateRequest req = new OfferUpdateRequest(Optional.empty(), Optional.of(newUnitId), Optional.empty(),
                    Optional.empty(), Optional.empty());

            service.update(offerId, req);

            assertThat(first.getPackSizeUnitId()).isEqualTo(newUnitId);
            assertThat(second.getPackSizeUnitId()).isEqualTo(newUnitId);
            verify(packagingRepository).saveAll(List.of(first, second));
        }

        @Test
        @DisplayName("price unit changed → pack size is re-labelled, never converted")
        void priceUnitChanged_leavesPackSizeUntouched() {
            RawmaterialSiteOffer existing = existingOffer();
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existing));

            RawmaterialSitePackaging only = packaging(existing.getPriceUnitId());
            when(packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId)).thenReturn(List.of(only));

            OfferUpdateRequest req = new OfferUpdateRequest(Optional.empty(), Optional.of(UUID.randomUUID()),
                    Optional.empty(), Optional.empty(), Optional.empty());

            service.update(offerId, req);

            assertThat(only.getPackSize()).isEqualByComparingTo(new BigDecimal("10"));
        }

        @Test
        @DisplayName("price unit unchanged → packagings are never loaded or written")
        void priceUnitUnchanged_doesNotTouchPackagings() {
            RawmaterialSiteOffer existing = existingOffer();
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existing));

            // Currency-only edit: the unit component is absent, so the offer keeps its unit.
            OfferUpdateRequest req = new OfferUpdateRequest(Optional.of("USD"), Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.empty());

            service.update(offerId, req);

            verify(packagingRepository, never()).findByOfferIdOrderByCreatedDateAsc(any(UUID.class));
            verify(packagingRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("offer has no packagings → nothing is written")
        void noPackagings_writesNothing() {
            RawmaterialSiteOffer existing = existingOffer();
            when(offerRepository.findById(offerId)).thenReturn(Optional.of(existing));
            when(packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId)).thenReturn(List.of());

            OfferUpdateRequest req = new OfferUpdateRequest(Optional.empty(), Optional.of(UUID.randomUUID()),
                    Optional.empty(), Optional.empty(), Optional.empty());

            service.update(offerId, req);

            verify(packagingRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("createOrUpdate that changes the unit also cascades")
        void createOrUpdate_alsoCascades() {
            // existingOffer() is built FROM createRequest, so it already carries that request's
            // unit. Re-point the stored offer at a different one, or there is no change to cascade.
            RawmaterialSiteOffer existing = existingOffer();
            UUID storedUnitId = UUID.randomUUID();
            existing.setPriceUnitId(storedUnitId);
            when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.of(existing));

            RawmaterialSitePackaging only = packaging(storedUnitId);
            when(packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId)).thenReturn(List.of(only));

            // createRequest carries a different price unit than the stored offer.
            service.createOrUpdate(siteId, createRequest);

            assertThat(only.getPackSizeUnitId()).isEqualTo(createRequest.priceUnitId());
            verify(packagingRepository).saveAll(List.of(only));
        }
    }

    // -------------------------------------------------------------------------
    // getOfferBySite
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getOfferBySite")
    class GetOfferBySite {

        @Test
        @DisplayName("offer exists → returns it")
        void offerExists_returnsIt() {
            RawmaterialSiteOffer existing = existingOffer();
            when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.of(existing));

            Optional<?> result = service.getOfferBySite(siteId);

            assertThatCode(() -> result.orElseThrow()).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("no offer → returns empty")
        void noOffer_returnsEmpty() {
            when(offerRepository.findByRawmaterialSiteId(siteId)).thenReturn(Optional.empty());

            Optional<?> result = service.getOfferBySite(siteId);

            assertThatCode(() -> {
                if (result.isPresent()) throw new AssertionError("Expected empty");
            }).doesNotThrowAnyException();
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private RawmaterialSiteOffer existingOffer() {
        RawmaterialSiteOffer o = OfferMapper.toEntity(createRequest, siteId);
        o.setId(offerId);
        return o;
    }
}
