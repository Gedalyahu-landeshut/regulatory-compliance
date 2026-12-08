package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.EquipmentType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateEquipmentRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.EquipmentResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateEquipmentRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.mapper.referencedata.formulation.EquipmentMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.specification.EquipmentSpecification;
import com.genericsoftware.regplatform.core.util.ConstraintViolations;
import com.genericsoftware.regplatform.core.util.TextNormalization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing equipment reference data.
 *
 * <p>
 * Each piece of equipment has one {@link EquipmentType} and belongs to one {@link Site}. The rules enforced here:
 * <ul>
 * <li>the name is trimmed and unique <strong>per site</strong>, ignoring case - the same name on two different sites is
 * accepted, and the refusal names the site;</li>
 * <li>the type and the site must exist (a precise 404, not a raw foreign-key error);</li>
 * <li>an <strong>inactive</strong> type or site cannot be chosen on create, nor when an update changes the type or the
 * site; an update that keeps the current type or site is accepted even if it has since been deactivated.</li>
 * </ul>
 *
 * <p>
 * The duplicate probe is not serialised against a concurrent write; {@code uq_equipment_site_name} is the
 * case-sensitive backstop and its violation is translated to the same 409.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class EquipmentService {

    static final String SITE_NAME_UNIQUE_CONSTRAINT = "uq_equipment_site_name";

    private static final String NAME_REQUIRED_KEY = "validation.equipment.name.required";
    private static final String DUPLICATE_ON_SITE_KEY = "exception.equipment.name.already.exists.on.site";
    private static final String NOT_FOUND_KEY = "exception.equipment.not.found.by.id";
    private static final String TYPE_NOT_FOUND_KEY = "exception.equipment.type.not.found.by.id";
    private static final String SITE_NOT_FOUND_KEY = "exception.site.not.found.by.id";
    private static final String INACTIVE_KEY = "exception.reference.data.inactive";

    private final EquipmentRepository repository;
    private final EquipmentTypeRepository equipmentTypeRepository;
    private final SiteReferenceDataRepository siteRepository;

    /**
     * Creates a piece of equipment.
     *
     * @param request the create request
     * @return the created equipment, with its type and site names
     * @throws ValidationException if the name is empty once trimmed
     * @throws ResourceNotFoundException if the type or the site does not exist
     * @throws BusinessRuleException if the type or the site is inactive
     * @throws DuplicateResourceException if the site already has equipment of that name, ignoring case
     */
    public EquipmentResponse create(CreateEquipmentRequest request) {
        String name = requireName(request.name());
        log.info("Creating equipment '{}' on site {}", name, request.siteId());

        EquipmentType type = findTypeOrThrow(request.equipmentTypeId());
        Site site = findSiteOrThrow(request.siteId());
        requireActive(type);
        requireActive(site);
        if (repository.existsByNameIgnoreCaseAndSiteId(name, site.getId())) {
            throw duplicateOnSite(name, site);
        }

        Equipment saved = saveOrTranslateConflict(EquipmentMapper.toEntity(request, type, site));
        log.info("Equipment created with ID: {}", saved.getId());
        return EquipmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EquipmentResponse findById(UUID id) {
        return EquipmentMapper.toResponse(getEntityById(id));
    }

    /**
     * Lists equipment, optionally filtered by a case-insensitive fragment of the equipment, type or site name. The type
     * and site are fetched with the page, not one query per row.
     *
     * @param search optional fragment; blank means no filter
     * @param pageable the page request
     * @return a page of equipment
     */
    @Transactional(readOnly = true)
    public Page<EquipmentResponse> findAll(Optional<String> search, Pageable pageable) {
        return repository.findAll(EquipmentSpecification.search(search), pageable).map(EquipmentMapper::toResponse);
    }

    /**
     * Updates equipment; only the fields present in the request change.
     *
     * @param id the equipment
     * @param request the update request
     * @return the updated equipment
     * @throws ResourceNotFoundException if the equipment, or a supplied type or site, does not exist
     * @throws ValidationException if a supplied name is empty once trimmed
     * @throws BusinessRuleException if the type or the site changes to an inactive one
     * @throws DuplicateResourceException if the resulting name is taken on the resulting site by other equipment
     */
    public EquipmentResponse update(UUID id, UpdateEquipmentRequest request) {
        log.info("Updating equipment with ID: {}", id);

        Equipment entity = getEntityById(id);
        String name = request.name().map(EquipmentService::requireName).orElse(entity.getName());
        EquipmentType newType = changedType(entity, request);
        Site newSite = changedSite(entity, request);
        Site targetSite = newSite != null ? newSite : entity.getSite();

        if ((request.name().isPresent() || newSite != null)
                && repository.existsByNameIgnoreCaseAndSiteIdAndIdNot(name, targetSite.getId(), id)) {
            throw duplicateOnSite(name, targetSite);
        }

        EquipmentMapper.updateEntity(request, entity, newType, newSite);
        Equipment updated = saveOrTranslateConflict(entity);
        log.info("Equipment updated with ID: {}", id);
        return EquipmentMapper.toResponse(updated);
    }

    /**
     * Deletes equipment. Nothing references equipment yet, so there is no in-use check.
     *
     * @param id the equipment
     * @throws ResourceNotFoundException if it does not exist
     */
    public void delete(UUID id) {
        log.info("Deleting equipment with ID: {}", id);

        repository.delete(getEntityById(id));

        log.info("Equipment deleted with ID: {}", id);
    }

    /**
     * Resolves the type a request moves the equipment to, or {@code null} when the type is not changing. An inactive
     * type is refused only when it differs from the current one.
     */
    private EquipmentType changedType(Equipment entity, UpdateEquipmentRequest request) {
        EquipmentType requested = request.equipmentTypeId().map(this::findTypeOrThrow).orElse(null);
        if (requested == null || requested.getId().equals(entity.getEquipmentType().getId())) {
            return null;
        }
        requireActive(requested);
        return requested;
    }

    /**
     * Resolves the site a request moves the equipment to, or {@code null} when the site is not changing. An inactive
     * site is refused only when it differs from the current one.
     */
    private Site changedSite(Equipment entity, UpdateEquipmentRequest request) {
        Site requested = request.siteId().map(this::findSiteOrThrow).orElse(null);
        if (requested == null || requested.getId().equals(entity.getSite().getId())) {
            return null;
        }
        requireActive(requested);
        return requested;
    }

    private Equipment getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Equipment not found with ID: {}", id);
            return new ResourceNotFoundException(NOT_FOUND_KEY, id);
        });
    }

    private EquipmentType findTypeOrThrow(UUID id) {
        return equipmentTypeRepository.findById(id).orElseThrow(() -> {
            log.warn("Equipment type not found with ID: {}", id);
            return new ResourceNotFoundException(TYPE_NOT_FOUND_KEY, id);
        });
    }

    private Site findSiteOrThrow(UUID id) {
        return siteRepository.findById(id).orElseThrow(() -> {
            log.warn("Site not found with ID: {}", id);
            return new ResourceNotFoundException(SITE_NOT_FOUND_KEY, id);
        });
    }

    private static void requireActive(EquipmentType type) {
        if (!Boolean.TRUE.equals(type.getActive())) {
            log.warn("Equipment type '{}' is inactive and cannot be chosen", type.getName());
            throw new BusinessRuleException(INACTIVE_KEY, type.getName());
        }
    }

    private static void requireActive(Site site) {
        if (!Boolean.TRUE.equals(site.getActive())) {
            log.warn("Site '{}' is inactive and cannot be chosen", site.getName());
            throw new BusinessRuleException(INACTIVE_KEY, site.getName());
        }
    }

    private static String requireName(String rawName) {
        String name = TextNormalization.trimToNull(rawName);
        if (name == null) {
            throw new ValidationException(NAME_REQUIRED_KEY);
        }
        return name;
    }

    private static DuplicateResourceException duplicateOnSite(String name, Site site) {
        log.warn("Equipment '{}' already exists on site '{}'", name, site.getName());
        return new DuplicateResourceException(DUPLICATE_ON_SITE_KEY, name, site.getName());
    }

    /**
     * Saves and flushes, translating the per-site unique-name constraint - and only that one - into the duplicate 409.
     * The flush is what makes the violation surface here rather than at commit.
     */
    private Equipment saveOrTranslateConflict(Equipment entity) {
        try {
            return repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.isViolationOf(ex, SITE_NAME_UNIQUE_CONSTRAINT)) {
                throw new DuplicateResourceException(DUPLICATE_ON_SITE_KEY, ex, entity.getName(),
                        entity.getSite().getName());
            }
            throw ex;
        }
    }
}
