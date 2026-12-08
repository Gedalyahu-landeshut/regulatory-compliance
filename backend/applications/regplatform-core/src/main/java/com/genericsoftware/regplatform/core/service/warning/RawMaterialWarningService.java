package com.genericsoftware.regplatform.core.service.warning;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.domain.warning.RawMaterialWarning;
import com.genericsoftware.regplatform.core.dto.warning.WarningResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateWarningRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateWarningRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.warning.WarningMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.warning.AlertLabelRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialWarningRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing warnings assigned to raw materials.
 *
 * <p>
 * Provides business logic for CRUD operations, validation, and querying of raw material warnings. Ensures that each raw
 * material can only have one warning per alert label.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialWarningService {

    private final RawMaterialWarningRepository repository;
    private final AlertLabelRepository alertLabelRepository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Adds a warning to a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request containing warning details
     * @return the created warning
     * @throws ResourceNotFoundException if the raw material or alert label is not found
     * @throws DuplicateResourceException if the raw material already has a warning for this alert label
     */
    public WarningResponse addWarning(UUID rawMaterialId, CreateWarningRequest request) {
        log.debug("Adding warning to raw material ID: {} with alert label ID: {}", rawMaterialId,
                request.alertLabelId());

        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(() -> {
            log.warn("Raw material not found with ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        });

        // Validate alert label exists
        AlertLabel alertLabel = alertLabelRepository.findById(request.alertLabelId()).orElseThrow(() -> {
            log.warn("Alert label not found with ID: {}", request.alertLabelId());
            return new ResourceNotFoundException("exception.alert.label.not.found.by.id", request.alertLabelId());
        });
        if (!alertLabel.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", alertLabel.getName());
        }

        // Check for duplicate warning
        if (repository.existsByRawMaterialIdAndAlertLabelId(rawMaterialId, request.alertLabelId())) {
            log.warn("Warning creation failed: raw material {} already has warning for alert label {}", rawMaterialId,
                    request.alertLabelId());
            throw new DuplicateResourceException("exception.warning.duplicate", rawMaterialId, request.alertLabelId());
        }

        RawMaterialWarning entity = RawMaterialWarning.builder().rawMaterial(rawMaterial).alertLabel(alertLabel)
                .pictogram(request.pictogram()).notes(request.notes()).build();

        RawMaterialWarning saved = repository.save(entity);
        log.info("Warning added to raw material {} with alert label {} (warning ID: {})", rawMaterialId,
                request.alertLabelId(), saved.getId());

        return WarningMapper.toResponse(saved);
    }

    /**
     * Retrieves a warning by its ID.
     *
     * @param warningId the warning ID
     * @return the warning response
     * @throws ResourceNotFoundException if the warning is not found
     */
    @Transactional(readOnly = true)
    public WarningResponse findById(UUID warningId) {
        log.debug("Finding warning by ID: {}", warningId);
        RawMaterialWarning entity = repository.findById(warningId).orElseThrow(() -> {
            log.warn("Warning not found with ID: {}", warningId);
            return new ResourceNotFoundException("exception.warning.not.found.by.id", warningId);
        });
        return WarningMapper.toResponse(entity);
    }

    /**
     * Retrieves all warnings for a raw material with pagination.
     *
     * @param rawMaterialId the raw material ID
     * @param pageable the pagination information
     * @return a page of warning responses
     */
    @Transactional(readOnly = true)
    public Page<WarningResponse> findByRawMaterial(UUID rawMaterialId, Pageable pageable) {
        log.debug("Finding warnings for raw material ID: {} with pageable: {}", rawMaterialId, pageable);
        return repository
                .findAll((root, query, cb) -> cb.equal(root.get("rawMaterial").get("id"), rawMaterialId), pageable)
                .map(WarningMapper::toResponse);
    }

    /**
     * Reads the ACTIVE alert labels, sorted by name ignoring case, in one query (MP-727, the formula Screening tab).
     *
     * <p>
     * A label whose {@code active} flag is {@code null} counts as active - the same rule as
     * {@link #findActiveWarnings(Collection)}, so a warning it returns always belongs to a label this method returns.
     * The list is not paginated: the Screening tab shows one column per active label.
     *
     * @return the active alert labels, sorted by name ignoring case
     * @since 1.0
     */
    @Transactional(readOnly = true)
    public List<AlertLabel> findActiveAlertLabels() {
        log.debug("Finding the active alert labels");
        return alertLabelRepository.findAll().stream().filter(RawMaterialWarningService::isActive)
                .sorted(Comparator.comparing(AlertLabel::getName, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    /**
     * Reads the warnings of several raw materials whose alert label is ACTIVE, in one query whatever the number of raw
     * materials (MP-727, the formula Screening tab).
     *
     * <p>
     * Each warning's alert label is fetch-joined, so reading it afterwards triggers no lazy load. An empty collection
     * answers an empty list without querying.
     *
     * @param rawMaterialIds the raw materials whose warnings are wanted
     * @return their warnings for active alert labels, alert label initialised, in no particular order
     * @since 1.0
     */
    @Transactional(readOnly = true)
    public List<RawMaterialWarning> findActiveWarnings(Collection<UUID> rawMaterialIds) {
        if (rawMaterialIds.isEmpty()) {
            return List.of();
        }
        log.debug("Finding the active-label warnings of {} raw material(s)", rawMaterialIds.size());
        return repository.findWithAlertLabelByRawMaterialIdIn(rawMaterialIds).stream()
                .filter(warning -> isActive(warning.getAlertLabel())).toList();
    }

    /**
     * Updates an existing warning.
     *
     * @param warningId the warning ID
     * @param request the update request containing optional fields
     * @return the updated warning
     * @throws ResourceNotFoundException if the warning is not found
     */
    public WarningResponse update(UUID warningId, UpdateWarningRequest request) {
        log.debug("Updating warning with ID: {}", warningId);

        RawMaterialWarning entity = repository.findById(warningId).orElseThrow(() -> {
            log.warn("Warning not found with ID: {}", warningId);
            return new ResourceNotFoundException("exception.warning.not.found.by.id", warningId);
        });

        WarningMapper.updateEntity(entity, request);
        RawMaterialWarning updated = repository.save(entity);

        log.info("Warning updated with ID: {}", warningId);
        return WarningMapper.toResponse(updated);
    }

    /**
     * Removes a warning from a raw material.
     *
     * @param warningId the warning ID
     * @throws ResourceNotFoundException if the warning is not found
     */
    public void removeWarning(UUID warningId) {
        log.debug("Removing warning with ID: {}", warningId);

        RawMaterialWarning entity = repository.findById(warningId).orElseThrow(() -> {
            log.warn("Warning not found with ID: {}", warningId);
            return new ResourceNotFoundException("exception.warning.not.found.by.id", warningId);
        });

        repository.delete(entity);
        log.info("Warning removed with ID: {}", warningId);
    }

    /** Whether an alert label is active; {@code null} counts as active, only an explicit {@code false} does not. */
    private static boolean isActive(AlertLabel label) {
        return !Boolean.FALSE.equals(label.getActive());
    }
}
