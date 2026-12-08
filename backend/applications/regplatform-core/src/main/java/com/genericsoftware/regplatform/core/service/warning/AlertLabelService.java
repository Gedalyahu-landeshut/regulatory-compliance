package com.genericsoftware.regplatform.core.service.warning;

import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.dto.warning.AlertLabelResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateAlertLabelRequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateAlertLabelRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.warning.AlertLabelMapper;
import com.genericsoftware.regplatform.core.repository.warning.AlertLabelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing alert labels used in raw material warnings.
 *
 * <p>
 * Provides business logic for CRUD operations and validation on alert label reference data. Ensures data integrity and
 * consistency across the system.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AlertLabelService {

    private final AlertLabelRepository repository;

    /**
     * Creates a new alert label.
     *
     * @param request the creation request containing alert label details
     * @return the created alert label
     * @throws DuplicateResourceException if an alert label with the same name already exists
     */
    public AlertLabelResponse create(CreateAlertLabelRequest request) {
        log.debug("Creating new alert label: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Alert label creation failed: duplicate name '{}'", request.name());
            throw new DuplicateResourceException("exception.duplicate.alert.label.name", request.name());
        }

        AlertLabel entity = AlertLabelMapper.toEntity(request);
        AlertLabel saved = repository.save(entity);

        log.info("Alert label created with ID: {}", saved.getId());
        return AlertLabelMapper.toResponse(saved);
    }

    /**
     * Retrieves an alert label by its ID.
     *
     * @param id the alert label ID
     * @return the alert label response
     * @throws ResourceNotFoundException if the alert label is not found
     */
    @Transactional(readOnly = true)
    public AlertLabelResponse findById(UUID id) {
        log.debug("Finding alert label by ID: {}", id);
        AlertLabel entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Alert label not found with ID: {}", id);
            return new ResourceNotFoundException("exception.alert.label.not.found.by.id", id);
        });
        return AlertLabelMapper.toResponse(entity);
    }

    /**
     * Retrieves all alert labels with pagination.
     *
     * @param pageable the pagination information
     * @return a page of alert label responses
     */
    @Transactional(readOnly = true)
    public Page<AlertLabelResponse> findAll(Pageable pageable) {
        log.debug("Finding all alert labels with pageable: {}", pageable);
        return repository.findAll(pageable).map(AlertLabelMapper::toResponse);
    }

    /**
     * Updates an existing alert label.
     *
     * @param id the alert label ID
     * @param request the update request containing optional fields
     * @return the updated alert label
     * @throws ResourceNotFoundException if the alert label is not found
     * @throws DuplicateResourceException if the new name already exists
     */
    public AlertLabelResponse update(UUID id, UpdateAlertLabelRequest request) {
        log.debug("Updating alert label with ID: {}", id);

        AlertLabel entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Alert label not found with ID: {}", id);
            return new ResourceNotFoundException("exception.alert.label.not.found.by.id", id);
        });

        // Check for duplicate name if updating
        if (request.name() != null) {
            if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
                log.warn("Alert label update failed: duplicate name '{}' (excluding ID: {})", request.name(), id);
                throw new DuplicateResourceException("exception.duplicate.alert.label.name", request.name());
            }
        }

        AlertLabelMapper.updateEntity(entity, request);
        AlertLabel updated = repository.save(entity);

        log.info("Alert label updated with ID: {}", updated.getId());
        return AlertLabelMapper.toResponse(updated);
    }

    /**
     * Deletes an alert label.
     *
     * @param id the alert label ID
     * @throws ResourceNotFoundException if the alert label is not found
     */
    public void delete(UUID id) {
        log.debug("Deleting alert label with ID: {}", id);

        AlertLabel entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Alert label not found with ID: {}", id);
            return new ResourceNotFoundException("exception.alert.label.not.found.by.id", id);
        });

        repository.delete(entity);
        log.info("Alert label deleted with ID: {}", id);
    }
}
