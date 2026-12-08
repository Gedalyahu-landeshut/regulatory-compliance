package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSiteRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SiteResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSiteRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.SiteMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.util.ConstraintViolations;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing Site reference data.
 *
 * <p>
 * Provides CRUD operations for sites.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SiteService {

    static final String EQUIPMENT_SITE_FK_CONSTRAINT = "fk_equipment_site";
    private static final String IN_USE_BY_EQUIPMENT_KEY = "exception.site.in.use.by.equipment";

    private final SiteReferenceDataRepository repository;
    private final EquipmentRepository equipmentRepository;

    /**
     * Creates a new site.
     *
     * @param request the create request
     * @return the created site response
     * @throws DuplicateResourceException if a site with the same code already exists
     */
    public SiteResponse create(CreateSiteRequest request) {
        log.info("Creating new site with code: {}", request.code());

        if (repository.existsByCode(request.code())) {
            log.warn("Site with code already exists: {}", request.code());
            throw new DuplicateResourceException("exception.site.code.already.exists", request.code());
        }

        Site entity = SiteMapper.toEntity(request);
        Site saved = repository.save(entity);

        log.info("Site created with ID: {}", saved.getId());
        return SiteMapper.toResponse(saved);
    }

    /**
     * Retrieves a site by ID.
     *
     * @param id the site ID
     * @return the site response
     * @throws ResourceNotFoundException if the site is not found
     */
    @Transactional(readOnly = true)
    public SiteResponse getById(UUID id) {
        log.debug("Fetching site with ID: {}", id);

        Site entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Site not found with ID: {}", id);
            return new ResourceNotFoundException("exception.site.not.found.by.id", id);
        });

        return SiteMapper.toResponse(entity);
    }

    /**
     * Retrieves all sites with pagination.
     *
     * @param pageable the pagination information
     * @return a page of site responses
     */
    @Transactional(readOnly = true)
    public Page<SiteResponse> getAll(Pageable pageable) {
        log.debug("Fetching sites with pagination: {}", pageable);
        return repository.findAll(pageable).map(SiteMapper::toResponse);
    }

    /**
     * Retrieves all sites with optional search filter and pagination.
     *
     * @param search optional search term for filtering sites by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of site responses
     */
    @Transactional(readOnly = true)
    public Page<SiteResponse> getAllFiltered(Optional<String> search, Pageable pageable) {
        log.debug("Fetching sites with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.searchByCodeOrName(search.get(), pageable).map(SiteMapper::toResponse);
        }
        return repository.findAll(pageable).map(SiteMapper::toResponse);
    }

    /**
     * Updates a site.
     *
     * @param id the site ID
     * @param request the update request
     * @return the updated site response
     * @throws ResourceNotFoundException if the site is not found
     * @throws DuplicateResourceException if the new code already exists (other than current entity)
     */
    public SiteResponse update(UUID id, UpdateSiteRequest request) {
        log.info("Updating site with ID: {}", id);

        Site entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Site not found with ID: {}", id);
            return new ResourceNotFoundException("exception.site.not.found.by.id", id);
        });

        if (request.code().isPresent()) {
            String newCode = request.code().get();
            if (repository.existsByCodeAndIdNot(newCode, id)) {
                log.warn("Site with code already exists: {}", newCode);
                throw new DuplicateResourceException("exception.site.code.already.exists", newCode);
            }
        }

        SiteMapper.updateEntity(request, entity);
        Site updated = repository.save(entity);

        log.info("Site updated with ID: {}", id);
        return SiteMapper.toResponse(updated);
    }

    /**
     * Deletes a site by ID.
     *
     * <p>
     * A site that has equipment cannot be deleted. Only equipment is pre-checked here; the older references to a site
     * (batches, formulas, ...) are still refused by their foreign keys alone.
     *
     * @param id the site ID
     * @throws ResourceNotFoundException if the site is not found
     * @throws ResourceInUseException if equipment is still on the site
     */
    public void delete(UUID id) {
        log.info("Deleting site with ID: {}", id);

        Site entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Site not found with ID: {}", id);
            return new ResourceNotFoundException("exception.site.not.found.by.id", id);
        });

        if (equipmentRepository.existsBySiteId(id)) {
            log.warn("Site '{}' has equipment and cannot be deleted", entity.getName());
            throw new ResourceInUseException(IN_USE_BY_EQUIPMENT_KEY, entity.getName());
        }

        deleteOrTranslateEquipmentConflict(entity);
        log.info("Site deleted with ID: {}", id);
    }

    /**
     * Deletes the site, translating the equipment foreign key - and only that one - into the same refusal the pre-check
     * raises, for equipment created between the pre-check and the delete. Every other integrity violation propagates
     * unchanged.
     */
    private void deleteOrTranslateEquipmentConflict(Site entity) {
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.isViolationOf(ex, EQUIPMENT_SITE_FK_CONSTRAINT)) {
                log.warn("Site '{}' rejected by {}", entity.getName(), EQUIPMENT_SITE_FK_CONSTRAINT);
                throw new ResourceInUseException(IN_USE_BY_EQUIPMENT_KEY, ex, entity.getName());
            }
            throw ex;
        }
    }
}
