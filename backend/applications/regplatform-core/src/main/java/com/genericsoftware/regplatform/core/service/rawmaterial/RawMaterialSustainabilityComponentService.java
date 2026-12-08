package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSustainabilityComponent;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialSustainabilityComponentRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSustainabilityComponentResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialSustainabilityComponentRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialSustainabilityComponentMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSustainabilityComponentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing raw material sustainability components.
 *
 * @since 4.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialSustainabilityComponentService {

    private final RawMaterialSustainabilityComponentRepository repository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialService rawMaterialService;
    private final CountryRepository countryRepository;

    public RawMaterialSustainabilityComponentResponse create(UUID rawMaterialId,
            CreateRawMaterialSustainabilityComponentRequest request) {
        log.debug("Creating raw material sustainability component for rawMaterialId: {}", rawMaterialId);

        rawMaterialService.findById(rawMaterialId);

        RawMaterial rawMaterial = rawMaterialRepository.getReferenceById(rawMaterialId);
        RawMaterialSustainabilityComponent entity =
                RawMaterialSustainabilityComponentMapper.toEntity(rawMaterialId, request);
        entity.setRawMaterial(rawMaterial);

        // Set geographic origin if provided
        if (request.geographicOriginCode() != null) {
            Country country = countryRepository.findById(request.geographicOriginCode()).orElseThrow(
                    () -> new ResourceNotFoundException("exception.country.not.found", request.geographicOriginCode()));
            entity.setGeographicOrigin(country);
        }

        RawMaterialSustainabilityComponent saved = repository.save(entity);
        log.info("Raw material sustainability component created with ID: {}", saved.getId());
        return RawMaterialSustainabilityComponentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RawMaterialSustainabilityComponentResponse findById(UUID id) {
        log.debug("Finding raw material sustainability component by ID: {}", id);
        RawMaterialSustainabilityComponent entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.sustainability.component.not.found", id));
        return RawMaterialSustainabilityComponentMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<RawMaterialSustainabilityComponentResponse> findByRawMaterialId(UUID rawMaterialId) {
        log.debug("Finding all sustainability components for rawMaterialId: {}", rawMaterialId);
        List<RawMaterialSustainabilityComponent> components =
                repository.findByRawMaterialIdOrderByDisplayOrder(rawMaterialId);
        return RawMaterialSustainabilityComponentMapper.toResponseList(components);
    }

    public RawMaterialSustainabilityComponentResponse update(UUID id,
            UpdateRawMaterialSustainabilityComponentRequest request) {
        log.debug("Updating raw material sustainability component with ID: {}", id);

        RawMaterialSustainabilityComponent entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.sustainability.component.not.found", id));

        RawMaterialSustainabilityComponentMapper.updateEntity(entity, request);
        RawMaterialSustainabilityComponent updated = repository.save(entity);

        log.info("Raw material sustainability component updated with ID: {}", updated.getId());
        return RawMaterialSustainabilityComponentMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.debug("Deleting raw material sustainability component with ID: {}", id);

        RawMaterialSustainabilityComponent entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.sustainability.component.not.found", id));

        repository.delete(entity);
        log.info("Raw material sustainability component deleted with ID: {}", id);
    }
}
