package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpmStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.SpmStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSpmStatusResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSpmStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialSpmStatusMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpmStatusRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.SpmStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing RawMaterialSpmStatus linking entities.
 *
 * <p>
 * Provides business logic for assigning SPM status assessments to raw materials. Ensures data integrity through
 * validation and prevents duplicate assessments (one per raw material).
 * </p>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialSpmStatusService {

    private final RawMaterialSpmStatusRepository repository;
    private final RawMaterialRepository rawMaterialRepository;
    private final SpmStatusRepository spmStatusRepository;

    /**
     * Assigns an SPM status assessment to a raw material.
     *
     * <p>
     * Validates that the raw material and SPM status both exist. Ensures only one SPM status assessment per raw
     * material by throwing DuplicateResourceException if one already exists.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request containing SPM status ID and assessment details
     * @return the created SPM status assessment response
     * @throws ResourceNotFoundException if raw material or SPM status not found
     * @throws DuplicateResourceException if raw material already has an SPM status assessment
     */
    public RawMaterialSpmStatusResponse create(UUID rawMaterialId, CreateRawMaterialSpmStatusRequest request) {
        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId));

        // Check if raw material already has an SPM status assessment
        if (repository.existsByRawMaterialId(rawMaterialId)) {
            throw new DuplicateResourceException("exception.duplicate.raw.material.spm.status", rawMaterialId);
        }

        // Validate SPM status exists
        SpmStatus spmStatus = spmStatusRepository.findById(request.spmStatusId()).orElseThrow(
                () -> new ResourceNotFoundException("exception.spm.status.not.found.by.id", request.spmStatusId()));
        if (!spmStatus.getActive()) {
            throw new BusinessRuleException("exception.reference.data.inactive", spmStatus.getStatusValue());
        }

        RawMaterialSpmStatus entity = RawMaterialSpmStatusMapper.toEntity(request);
        entity.setRawMaterial(rawMaterial);
        entity.setSpmStatus(spmStatus);
        RawMaterialSpmStatus saved = repository.save(entity);

        return RawMaterialSpmStatusMapper.toResponse(saved);
    }

    /**
     * Retrieves the SPM status assessment for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the SPM status assessment response
     * @throws ResourceNotFoundException if no assessment found for the raw material
     */
    @Transactional(readOnly = true)
    public RawMaterialSpmStatusResponse findByRawMaterialId(UUID rawMaterialId) {
        return repository.findByRawMaterialId(rawMaterialId).map(RawMaterialSpmStatusMapper::toResponse).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.spm.status.not.found", rawMaterialId));
    }

    /**
     * Retrieves an SPM status assessment by ID.
     *
     * @param id the assessment ID
     * @return the SPM status assessment response
     * @throws ResourceNotFoundException if assessment not found
     */
    @Transactional(readOnly = true)
    public RawMaterialSpmStatusResponse findById(UUID id) {
        return repository.findById(id).map(RawMaterialSpmStatusMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.spm.status.id.not.found", id));
    }

    /**
     * Updates an existing SPM status assessment.
     *
     * <p>
     * Only fields present in the request are updated. All other fields retain their existing values.
     * </p>
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request with optional fields
     * @return the updated SPM status assessment response
     * @throws ResourceNotFoundException if raw material or assessment not found
     */
    public RawMaterialSpmStatusResponse update(UUID rawMaterialId, UpdateRawMaterialSpmStatusRequest request) {
        // Validate raw material exists
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        }

        RawMaterialSpmStatus entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.spm.status.not.found", rawMaterialId));

        RawMaterialSpmStatusMapper.updateEntity(entity, request);
        RawMaterialSpmStatus saved = repository.saveAndFlush(entity);

        return RawMaterialSpmStatusMapper.toResponse(saved);
    }

    /**
     * Removes the SPM status assessment from a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @throws ResourceNotFoundException if raw material not found or has no assessment
     */
    public void delete(UUID rawMaterialId) {
        // Validate raw material exists
        if (!rawMaterialRepository.existsById(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        }

        // Validate assessment exists
        if (!repository.existsByRawMaterialId(rawMaterialId)) {
            throw new ResourceNotFoundException("exception.raw.material.spm.status.not.found", rawMaterialId);
        }

        repository.deleteByRawMaterialId(rawMaterialId);
    }
}
