package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSiteOffer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePackaging;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSitePriceBracket;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.PackagingType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.bracket.BracketResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingCreateRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.pricinggrid.packaging.PackagingUpdateRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.PackagingMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.PriceBracketMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteOfferRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePackagingRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSitePriceBracketRepository;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.PackagingTypeService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing {@link RawmaterialSitePackaging} entities.
 *
 * <p>
 * A packaging belongs to an offer; the offer is resolved via the site's rawmaterial_site_id. Pack size changes trigger
 * re-validation of all child brackets: each bracket's qty_from and qty_to must remain a multiple of the new pack size.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PackagingService {

    private final RawmaterialSitePackagingRepository packagingRepository;
    private final RawmaterialSiteOfferRepository offerRepository;
    private final RawmaterialSitePriceBracketRepository bracketRepository;
    private final PackagingTypeService packagingTypeService;

    /**
     * Creates a new packaging under the active offer for the given site.
     *
     * @param rawmaterialSiteId the rawmaterial site identifier
     * @param request the create request
     * @return the created packaging response
     * @throws ResourceNotFoundException if no offer exists for the site, or if the packaging type does not exist
     * @throws BusinessRuleException if the packaging type is inactive
     */
    public PackagingResponse create(UUID rawmaterialSiteId, PackagingCreateRequest request) {
        log.info("Creating packaging for rawmaterial site: {}", rawmaterialSiteId);

        RawmaterialSiteOffer offer = offerRepository.findByRawmaterialSiteId(rawmaterialSiteId).orElseThrow(
                () -> new ResourceNotFoundException("exception.offer.not.found.for.site", rawmaterialSiteId));

        resolveActivePackagingType(request.packagingTypeId());

        RawmaterialSitePackaging entity = PackagingMapper.toEntity(request, offer.getId());
        RawmaterialSitePackaging saved = packagingRepository.save(entity);
        log.info("Packaging {} created for offer {}", saved.getId(), offer.getId());
        return toResponse(saved);
    }

    /**
     * Partially updates an existing packaging.
     *
     * <p>
     * If {@code packSize} is being changed, all child brackets are re-validated: their qty_from and qty_to must be
     * multiples of the new pack size. If any violation is found, a {@link BusinessRuleException} is thrown listing the
     * number of violating brackets.
     *
     * @param packagingId the packaging identifier
     * @param request the update request (all fields optional)
     * @return the updated packaging response
     * @throws ResourceNotFoundException if the packaging does not exist or the packaging type does not exist
     * @throws BusinessRuleException if the packaging type is inactive, or pack size change violates bracket multiples
     */
    public PackagingResponse update(UUID packagingId, PackagingUpdateRequest request) {
        log.info("Updating packaging: {}", packagingId);

        RawmaterialSitePackaging entity = packagingRepository.findById(packagingId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.packaging.not.found.by.id", packagingId));

        if (request.packagingTypeId().isPresent()) {
            resolveActivePackagingType(request.packagingTypeId().get());
        }

        boolean packSizeChanging =
                request.packSize().isPresent() && !request.packSize().get().equals(entity.getPackSize());

        PackagingMapper.updateEntity(request, entity);

        if (packSizeChanging) {
            validateBracketsAgainstNewPackSize(packagingId, entity.getPackSize());
        }

        RawmaterialSitePackaging saved = packagingRepository.save(entity);
        log.info("Packaging {} updated", packagingId);
        return toResponse(saved);
    }

    /**
     * Deletes a packaging and all its brackets (cascaded by the database).
     *
     * @param packagingId the packaging identifier
     * @throws ResourceNotFoundException if the packaging does not exist
     */
    public void delete(UUID packagingId) {
        log.info("Deleting packaging: {}", packagingId);

        if (!packagingRepository.existsById(packagingId)) {
            throw new ResourceNotFoundException("exception.packaging.not.found.by.id", packagingId);
        }

        packagingRepository.deleteById(packagingId);
        log.info("Packaging {} deleted", packagingId);
    }

    /**
     * Returns all packagings for a given offer, ordered by creation date.
     *
     * @param offerId the offer identifier
     * @return list of packaging responses
     */
    @Transactional(readOnly = true)
    public List<PackagingResponse> findByOffer(UUID offerId) {
        return packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId).stream().map(this::toResponse).toList();
    }

    // -------------------------------------------------------------------------
    // Package-private — for PricingGridService
    // -------------------------------------------------------------------------

    List<RawmaterialSitePackaging> findEntitiesByOffer(UUID offerId) {
        return packagingRepository.findByOfferIdOrderByCreatedDateAsc(offerId);
    }

    // -------------------------------------------------------------------------
    // Validation helpers
    // -------------------------------------------------------------------------

    private PackagingType resolveActivePackagingType(UUID packagingTypeId) {
        PackagingType pt = packagingTypeService.getEntityOrThrow(packagingTypeId);
        if (!Boolean.TRUE.equals(pt.getActive())) {
            throw new BusinessRuleException("exception.reference.data.inactive", pt.getLabel());
        }
        return pt;
    }

    private void validateBracketsAgainstNewPackSize(UUID packagingId, BigDecimal newPackSize) {
        List<RawmaterialSitePriceBracket> brackets = bracketRepository.findByPackagingIdOrderByQtyFromAsc(packagingId);

        long violations = brackets.stream().filter(b -> !isMultiple(b.getQtyFrom(), newPackSize)
                || (b.getQtyTo() != null && !isMultiple(b.getQtyTo(), newPackSize))).count();

        if (violations > 0) {
            throw new BusinessRuleException("error.packaging.pack.size.change.violations", violations);
        }
    }

    private boolean isMultiple(BigDecimal value, BigDecimal divisor) {
        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }
        return value.remainder(divisor).compareTo(BigDecimal.ZERO) == 0;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private PackagingResponse toResponse(RawmaterialSitePackaging entity) {
        RawmaterialSitePackaging loaded = packagingRepository.findById(entity.getId()).orElseThrow();
        List<BracketResponse> brackets =
                PriceBracketMapper.toResponseList(bracketRepository.findByPackagingIdOrderByQtyFromAsc(entity.getId()));
        return PackagingMapper.toResponse(loaded, brackets);
    }
}
