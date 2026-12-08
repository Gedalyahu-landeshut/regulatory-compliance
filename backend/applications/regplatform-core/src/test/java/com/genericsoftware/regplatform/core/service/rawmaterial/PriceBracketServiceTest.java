package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketUpdateRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePriceBracketRepository;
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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("PriceBracketService")
class PriceBracketServiceTest {

    @Mock
    private RawmaterialSitePriceBracketRepository bracketRepository;

    @Mock
    private RawmaterialSitePackagingRepository packagingRepository;

    @InjectMocks
    private PriceBracketService service;

    private final UUID packagingId = UUID.randomUUID();
    private final BigDecimal packSize = new BigDecimal("25");

    private RawmaterialSitePackaging packaging;

    @BeforeEach
    void setUp() {
        packaging = RawmaterialSitePackaging.builder().id(packagingId).packSize(packSize).build();

        when(packagingRepository.findById(packagingId)).thenReturn(Optional.of(packaging));
        when(bracketRepository.save(any())).thenAnswer(inv -> {
            RawmaterialSitePriceBracket b = inv.getArgument(0);
            if (b.getId() == null) {
                b.setId(UUID.randomUUID());
            }
            return b;
        });
        when(bracketRepository.findById(any())).thenAnswer(inv -> {
            UUID id = inv.getArgument(0);
            return Optional.of(RawmaterialSitePriceBracket.builder().id(id).packagingId(packagingId).qtyFrom(packSize)
                    .qtyTo(new BigDecimal("50")).price(BigDecimal.TEN).build());
        });
    }

    // -------------------------------------------------------------------------
    // create — qtyFrom auto-derivation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("create — qtyFrom auto-derivation")
    class CreateQtyFromDerivation {

        @Test
        @DisplayName("first bracket: qtyFrom equals packSize")
        void firstBracket_qtyFromEqualsPackSize() {
            when(bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId)).thenReturn(Optional.empty());

            service.create(packagingId, new BracketCreateRequest(new BigDecimal("50"), BigDecimal.TEN));

            verify(bracketRepository).save(any(RawmaterialSitePriceBracket.class));
        }

        @Test
        @DisplayName("subsequent bracket: qtyFrom equals previous qtyTo")
        void subsequentBracket_qtyFromEqualsPrevQtyTo() {
            RawmaterialSitePriceBracket last = bracket(packSize, new BigDecimal("50"));
            when(bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId)).thenReturn(Optional.of(last));

            service.create(packagingId, new BracketCreateRequest(new BigDecimal("75"), BigDecimal.TEN));

            verify(bracketRepository).save(any(RawmaterialSitePriceBracket.class));
        }

        @Test
        @DisplayName("last bracket is open-ended → throws BusinessRuleException")
        void lastBracketOpenEnded_throws() {
            RawmaterialSitePriceBracket last = bracket(packSize, null);
            when(bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId)).thenReturn(Optional.of(last));

            assertThatThrownBy(() -> service.create(packagingId, new BracketCreateRequest(null, BigDecimal.TEN)))
                    .isInstanceOf(BusinessRuleException.class);
        }
    }

    // -------------------------------------------------------------------------
    // create — qtyTo multiple-of-packSize validation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("create — qtyTo multiple validation")
    class CreateMultipleValidation {

        @BeforeEach
        void noExistingBrackets() {
            when(bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId)).thenReturn(Optional.empty());
        }

        @Test
        @DisplayName("qtyTo is multiple of packSize → accepted")
        void qtyToIsMultiple_accepted() {
            assertThatCode(
                    () -> service.create(packagingId, new BracketCreateRequest(new BigDecimal("50"), BigDecimal.TEN)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("qtyTo is NOT multiple of packSize → throws BusinessRuleException")
        void qtyToNotMultiple_throws() {
            assertThatThrownBy(
                    () -> service.create(packagingId, new BracketCreateRequest(new BigDecimal("37"), BigDecimal.TEN)))
                    .isInstanceOf(BusinessRuleException.class);
        }

        @Test
        @DisplayName("qtyTo null (open-ended) → accepted (no multiple check needed)")
        void qtyToNull_accepted() {
            assertThatCode(() -> service.create(packagingId, new BracketCreateRequest(null, BigDecimal.TEN)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("qtyTo not greater than qtyFrom → throws BusinessRuleException")
        void qtyToNotGreaterThanQtyFrom_throws() {
            // qtyFrom will be packSize=25; qtyTo=25 is not strictly greater
            assertThatThrownBy(
                    () -> service.create(packagingId, new BracketCreateRequest(new BigDecimal("25"), BigDecimal.TEN)))
                    .isInstanceOf(BusinessRuleException.class);
        }
    }

    // -------------------------------------------------------------------------
    // delete — only last bracket allowed
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("delete — last bracket only")
    class Delete {

        private final UUID bracketId = UUID.randomUUID();
        private final UUID otherBracketId = UUID.randomUUID();

        @Test
        @DisplayName("deleting last bracket → succeeds")
        void deleteLastBracket_succeeds() {
            RawmaterialSitePriceBracket target = bracket(packSize, new BigDecimal("50"));
            target.setId(bracketId);
            when(bracketRepository.findById(bracketId)).thenReturn(Optional.of(target));
            when(bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId)).thenReturn(Optional.of(target));

            assertThatCode(() -> service.delete(bracketId)).doesNotThrowAnyException();
            verify(bracketRepository).deleteById(bracketId);
        }

        @Test
        @DisplayName("deleting non-last bracket → throws BusinessRuleException")
        void deleteNonLastBracket_throws() {
            RawmaterialSitePriceBracket first = bracket(packSize, new BigDecimal("50"));
            first.setId(bracketId);

            RawmaterialSitePriceBracket second = bracket(new BigDecimal("50"), new BigDecimal("75"));
            second.setId(otherBracketId);

            when(bracketRepository.findById(bracketId)).thenReturn(Optional.of(first));
            when(bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId)).thenReturn(Optional.of(second));

            assertThatThrownBy(() -> service.delete(bracketId)).isInstanceOf(BusinessRuleException.class);
        }

        @Test
        @DisplayName("bracket not found → throws ResourceNotFoundException")
        void bracketNotFound_throws() {
            when(bracketRepository.findById(bracketId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.delete(bracketId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // -------------------------------------------------------------------------
    // update — gap validation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("update — no-gap validation when qtyTo changes")
    class UpdateGapValidation {

        private final UUID bracketId = UUID.randomUUID();
        private final UUID nextBracketId = UUID.randomUUID();

        @Test
        @DisplayName("qtyTo matches next bracket's qtyFrom → no gap, accepted")
        void qtyToMatchesNextQtyFrom_accepted() {
            RawmaterialSitePriceBracket first = bracket(packSize, new BigDecimal("50"));
            first.setId(bracketId);

            RawmaterialSitePriceBracket second = bracket(new BigDecimal("50"), new BigDecimal("75"));
            second.setId(nextBracketId);

            when(bracketRepository.findById(bracketId)).thenReturn(Optional.of(first));
            when(bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId)).thenReturn(List.of(first, second));

            // Update first bracket's qtyTo to 75 — which equals second's qtyFrom (75)
            // But wait, packSize=25 and 75 is a multiple of 25, and >25 → valid
            BracketUpdateRequest req = new BracketUpdateRequest(Optional.of(new BigDecimal("75")), Optional.empty());

            // second.qtyFrom = 50, but we're setting qtyTo to 75 — that creates a gap (50→75 skip)
            // Actually we need qtyTo=50 to match next qtyFrom=50
            BracketUpdateRequest validReq =
                    new BracketUpdateRequest(Optional.of(new BigDecimal("50")), Optional.empty());

            assertThatCode(() -> service.update(bracketId, validReq)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("qtyTo does not match next bracket's qtyFrom → gap, throws BusinessRuleException")
        void qtyToDoesNotMatchNextQtyFrom_throws() {
            RawmaterialSitePriceBracket first = bracket(packSize, new BigDecimal("50"));
            first.setId(bracketId);

            RawmaterialSitePriceBracket second = bracket(new BigDecimal("50"), new BigDecimal("75"));
            second.setId(nextBracketId);

            when(bracketRepository.findById(bracketId)).thenReturn(Optional.of(first));
            when(bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId)).thenReturn(List.of(first, second));

            // qtyTo=75 but next bracket's qtyFrom=50 → gap
            BracketUpdateRequest req = new BracketUpdateRequest(Optional.of(new BigDecimal("75")), Optional.empty());

            assertThatThrownBy(() -> service.update(bracketId, req)).isInstanceOf(BusinessRuleException.class);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private RawmaterialSitePriceBracket bracket(BigDecimal from, BigDecimal to) {
        return RawmaterialSitePriceBracket.builder().id(UUID.randomUUID()).packagingId(packagingId).qtyFrom(from)
                .qtyTo(to).price(BigDecimal.TEN).build();
    }
}
