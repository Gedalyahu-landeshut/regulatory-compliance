package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketUpdateRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.PriceBracketMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePriceBracketRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing {@link RawmaterialSitePriceBracket} entities.
 *
 * <p>
 * Business rules enforced here:
 * <ul>
 * <li>{@code qtyFrom} is auto-derived — equals pack size for the first bracket, or the previous bracket's {@code qtyTo}
 * for subsequent brackets. It is never user-supplied.</li>
 * <li>{@code qtyTo}, when provided, must be a multiple of the packaging's pack size and strictly greater than
 * {@code qtyFrom}.</li>
 * <li>Only the last bracket (highest {@code qtyFrom}) of a packaging may be deleted.</li>
 * <li>When updating {@code qtyTo}, the next bracket's {@code qtyFrom} must still equal the new {@code qtyTo} (no
 * gaps).</li>
 * </ul>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PriceBracketService {

    private final RawmaterialSitePriceBracketRepository bracketRepository;
    private final RawmaterialSitePackagingRepository packagingRepository;

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    /**
     * Creates a new price bracket for the given packaging.
     *
     * <p>
     * {@code qtyFrom} is auto-derived: if the packaging has no brackets yet, it equals the pack size; otherwise it
     * equals the {@code qtyTo} of the current last bracket.
     *
     * @param packagingId the parent packaging identifier
     * @param request the create request
     * @return the created bracket response
     * @throws ResourceNotFoundException if the packaging does not exist
     * @throws BusinessRuleException if the last bracket has no {@code qtyTo} (open-ended), or if {@code qtyTo} is not a
     * multiple of the pack size
     */
    public BracketResponse create(UUID packagingId, BracketCreateRequest request) {
        log.info("Creating price bracket for packaging: {}", packagingId);

        RawmaterialSitePackaging packaging = getPackagingOrThrow(packagingId);
        BigDecimal packSize = packaging.getPackSize();

        BigDecimal qtyFrom = deriveQtyFrom(packagingId, packSize);

        if (request.qtyTo() != null) {
            validateMultiple(request.qtyTo(), packSize, "error.pricebracket.qty.not.multiple");
            if (request.qtyTo().compareTo(qtyFrom) <= 0) {
                throw new BusinessRuleException("error.pricebracket.qty.to.not.greater", qtyFrom, request.qtyTo());
            }
        }

        RawmaterialSitePriceBracket saved =
                bracketRepository.save(PriceBracketMapper.toEntity(request, packagingId, qtyFrom));
        log.info("Price bracket {} created for packaging {}", saved.getId(), packagingId);
        return toResponse(saved);
    }

    /**
     * Partially updates an existing bracket.
     *
     * <p>
     * {@code qtyFrom} is immutable. If {@code qtyTo} is changed, it must be a multiple of the pack size, greater than
     * {@code qtyFrom}, and equal to the {@code qtyFrom} of the immediately following bracket (no gaps allowed).
     *
     * @param bracketId the bracket identifier
     * @param request the update request (all fields optional)
     * @return the updated bracket response
     * @throws ResourceNotFoundException if the bracket does not exist
     * @throws BusinessRuleException if any validation rule is violated
     */
    public BracketResponse update(UUID bracketId, BracketUpdateRequest request) {
        log.info("Updating price bracket: {}", bracketId);

        RawmaterialSitePriceBracket entity = getBracketOrThrow(bracketId);
        RawmaterialSitePackaging packaging = getPackagingOrThrow(entity.getPackagingId());
        BigDecimal packSize = packaging.getPackSize();

        PriceBracketMapper.updateEntity(request, entity);

        if (request.qtyTo().isPresent()) {
            BigDecimal newQtyTo = entity.getQtyTo();
            if (newQtyTo != null) {
                validateMultiple(newQtyTo, packSize, "error.pricebracket.qty.not.multiple");
                if (newQtyTo.compareTo(entity.getQtyFrom()) <= 0) {
                    throw new BusinessRuleException("error.pricebracket.qty.to.not.greater", entity.getQtyFrom(),
                            newQtyTo);
                }
                validateNoGapWithNext(entity, newQtyTo);
            }
        }

        RawmaterialSitePriceBracket saved = bracketRepository.save(entity);
        log.info("Price bracket {} updated", bracketId);
        return toResponse(saved);
    }

    /**
     * Deletes the last price bracket for its packaging.
     *
     * <p>
     * Only the bracket with the highest {@code qtyFrom} may be deleted. Deleting a bracket that has subsequent brackets
     * would leave gaps in the qty chain.
     *
     * @param bracketId the bracket identifier
     * @throws ResourceNotFoundException if the bracket does not exist
     * @throws BusinessRuleException if the bracket is not the last one for its packaging
     */
    public void delete(UUID bracketId) {
        log.info("Deleting price bracket: {}", bracketId);

        RawmaterialSitePriceBracket entity = getBracketOrThrow(bracketId);

        RawmaterialSitePriceBracket last =
                bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(entity.getPackagingId()).orElseThrow();

        if (!last.getId().equals(bracketId)) {
            throw new BusinessRuleException("error.pricebracket.not.last");
        }

        bracketRepository.deleteById(bracketId);
        log.info("Price bracket {} deleted", bracketId);
    }

    /**
     * Returns all brackets for the given packaging, ordered by qty_from ascending.
     *
     * @param packagingId the packaging identifier
     * @return list of bracket responses
     */
    @Transactional(readOnly = true)
    public List<BracketResponse> findByPackaging(UUID packagingId) {
        return PriceBracketMapper.toResponseList(bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId));
    }

    // -------------------------------------------------------------------------
    // Validation helpers
    // -------------------------------------------------------------------------

    private BigDecimal deriveQtyFrom(UUID packagingId, BigDecimal packSize) {
        return bracketRepository.findTopByPackagingIdOrderByQtyFromDesc(packagingId).map(last -> {
            if (last.getQtyTo() == null) {
                throw new BusinessRuleException("error.pricebracket.last.open.ended");
            }
            return last.getQtyTo();
        }).orElse(packSize);
    }

    private void validateMultiple(BigDecimal value, BigDecimal divisor, String messageKey) {
        if (divisor.compareTo(BigDecimal.ZERO) != 0 && value.remainder(divisor).compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessRuleException(messageKey, value.toPlainString(), divisor.toPlainString());
        }
    }

    private void validateNoGapWithNext(RawmaterialSitePriceBracket entity, BigDecimal newQtyTo) {
        List<RawmaterialSitePriceBracket> all =
                bracketRepository.findByPackagingIdOrderByQtyFromAsc(entity.getPackagingId());

        for (int i = 0; i < all.size() - 1; i++) {
            if (all.get(i).getId().equals(entity.getId())) {
                BigDecimal nextQtyFrom = all.get(i + 1).getQtyFrom();
                if (newQtyTo.compareTo(nextQtyFrom) != 0) {
                    throw new BusinessRuleException("error.pricebracket.qty.gap", newQtyTo.toPlainString(),
                            nextQtyFrom.toPlainString());
                }
                break;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private RawmaterialSitePackaging getPackagingOrThrow(UUID packagingId) {
        return packagingRepository.findById(packagingId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.packaging.not.found.by.id", packagingId));
    }

    private RawmaterialSitePriceBracket getBracketOrThrow(UUID bracketId) {
        return bracketRepository.findById(bracketId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.pricebracket.not.found.by.id", bracketId));
    }

    private BracketResponse toResponse(RawmaterialSitePriceBracket entity) {
        return bracketRepository.findById(entity.getId()).map(PriceBracketMapper::toResponse).orElseThrow();
    }
}
