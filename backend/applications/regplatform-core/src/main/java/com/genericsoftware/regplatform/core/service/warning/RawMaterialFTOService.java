package com.genericsoftware.regplatform.core.service.warning;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.warning.RawMaterialFTO;
import com.genericsoftware.regplatform.core.dto.warning.FTOResponse;
import com.genericsoftware.regplatform.core.dto.warning.CreateFTORequest;
import com.genericsoftware.regplatform.core.dto.warning.UpdateFTORequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.warning.FTOMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialFTORepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing Freedom to Operate (FTO) information associated with raw materials.
 *
 * <p>
 * Provides business logic for creating, updating, retrieving, and deleting FTO information. Supports an upsert pattern
 * where creating FTO information for a raw material that already has it will update it instead.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialFTOService {

    private final RawMaterialFTORepository repository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Creates or updates FTO information for a raw material (upsert pattern).
     *
     * @param rawMaterialId the raw material ID
     * @param request the creation request containing FTO details
     * @return the created or updated FTO response
     * @throws ResourceNotFoundException if the raw material is not found
     */
    public FTOResponse createOrUpdate(UUID rawMaterialId, CreateFTORequest request) {
        log.debug("Creating or updating FTO information for raw material ID: {}", rawMaterialId);

        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(() -> {
            log.warn("Raw material not found with ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId);
        });

        // Find existing FTO or create new one
        RawMaterialFTO entity = repository.findByRawMaterialId(rawMaterialId)
                .orElse(RawMaterialFTO.builder().rawMaterial(rawMaterial).build());

        entity.setFtoText(request.ftoText());
        RawMaterialFTO saved = repository.save(entity);

        log.info("FTO information created or updated for raw material ID: {}", rawMaterialId);
        return FTOMapper.toResponse(saved);
    }

    /**
     * Retrieves FTO information for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return the FTO response
     * @throws ResourceNotFoundException if the FTO information is not found
     */
    @Transactional(readOnly = true)
    public FTOResponse getByRawMaterial(UUID rawMaterialId) {
        log.debug("Finding FTO information for raw material ID: {}", rawMaterialId);
        RawMaterialFTO entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("FTO information not found for raw material ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.fto.not.found.for.raw.material", rawMaterialId);
        });
        return FTOMapper.toResponse(entity);
    }

    /**
     * Updates existing FTO information.
     *
     * @param rawMaterialId the raw material ID
     * @param request the update request containing optional fields
     * @return the updated FTO response
     * @throws ResourceNotFoundException if the FTO information is not found
     */
    public FTOResponse update(UUID rawMaterialId, UpdateFTORequest request) {
        log.debug("Updating FTO information for raw material ID: {}", rawMaterialId);

        RawMaterialFTO entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("FTO information not found for raw material ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.fto.not.found.for.raw.material", rawMaterialId);
        });

        FTOMapper.updateEntity(entity, request);
        RawMaterialFTO updated = repository.save(entity);

        log.info("FTO information updated for raw material ID: {}", rawMaterialId);
        return FTOMapper.toResponse(updated);
    }

    /**
     * Deletes FTO information for a raw material.
     *
     * @param rawMaterialId the raw material ID
     * @throws ResourceNotFoundException if the FTO information is not found
     */
    public void delete(UUID rawMaterialId) {
        log.debug("Deleting FTO information for raw material ID: {}", rawMaterialId);

        RawMaterialFTO entity = repository.findByRawMaterialId(rawMaterialId).orElseThrow(() -> {
            log.warn("FTO information not found for raw material ID: {}", rawMaterialId);
            return new ResourceNotFoundException("exception.fto.not.found.for.raw.material", rawMaterialId);
        });

        repository.delete(entity);
        log.info("FTO information deleted for raw material ID: {}", rawMaterialId);
    }
}
