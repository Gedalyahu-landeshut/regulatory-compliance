package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCountryOrigin;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialCountryOriginRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCountryOriginResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialCountryOriginRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialCountryOriginMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCountryOriginRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing raw material country origin sourcing.
 *
 * @since 4.1.1
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialCountryOriginService {

    private final RawMaterialCountryOriginRepository repository;
    private final RawMaterialRepository rawMaterialRepository;
    private final RawMaterialService rawMaterialService;
    private final CountryRepository countryRepository;

    public RawMaterialCountryOriginResponse create(UUID rawMaterialId, CreateRawMaterialCountryOriginRequest request) {
        log.debug("Creating raw material country origin for rawMaterialId: {}, countryCode: {}", rawMaterialId,
                request.countryCode());

        rawMaterialService.findById(rawMaterialId);

        Country country = countryRepository.findById(request.countryCode())
                .orElseThrow(() -> new ResourceNotFoundException("exception.country.not.found", request.countryCode()));

        if (repository.existsByRawMaterialIdAndCountryCode(rawMaterialId, request.countryCode())) {
            throw new DuplicateResourceException("exception.duplicate.raw.material.country.origin",
                    request.countryCode());
        }

        RawMaterial rawMaterial = rawMaterialRepository.getReferenceById(rawMaterialId);
        RawMaterialCountryOrigin entity = RawMaterialCountryOriginMapper.toEntity(rawMaterialId, request);
        entity.setRawMaterial(rawMaterial);
        entity.setCountry(country);
        RawMaterialCountryOrigin saved = repository.save(entity);

        log.info("Raw material country origin created with ID: {}", saved.getId());
        return RawMaterialCountryOriginMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RawMaterialCountryOriginResponse findById(UUID id) {
        log.debug("Finding raw material country origin by ID: {}", id);
        RawMaterialCountryOrigin entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.country.origin.not.found", id));
        return RawMaterialCountryOriginMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<RawMaterialCountryOriginResponse> findByRawMaterialId(UUID rawMaterialId) {
        log.debug("Finding all country origins for rawMaterialId: {}", rawMaterialId);
        List<RawMaterialCountryOrigin> origins = repository.findByRawMaterialIdOrderByDisplayOrder(rawMaterialId);
        return RawMaterialCountryOriginMapper.toResponseList(origins);
    }

    public RawMaterialCountryOriginResponse update(UUID id, UpdateRawMaterialCountryOriginRequest request) {
        log.debug("Updating raw material country origin with ID: {}", id);

        RawMaterialCountryOrigin entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.country.origin.not.found", id));

        request.countryCode().ifPresent(code -> {
            Country country = countryRepository.findById(code)
                    .orElseThrow(() -> new ResourceNotFoundException("exception.country.not.found", code));
            entity.setCountry(country);
        });

        // Validate percentage if provided
        request.percentage().ifPresent(percentage -> {
            BigDecimal minValue = new BigDecimal("0.0001");
            BigDecimal maxValue = new BigDecimal("100.0000");
            if (percentage.compareTo(minValue) < 0 || percentage.compareTo(maxValue) > 0) {
                log.warn("Invalid percentage value for country origin: {}", percentage);
                throw new BusinessRuleException("validation.percentage.range", percentage);
            }
        });

        RawMaterialCountryOriginMapper.updateEntity(entity, request);
        RawMaterialCountryOrigin updated = repository.save(entity);

        log.info("Raw material country origin updated with ID: {}", updated.getId());
        return RawMaterialCountryOriginMapper.toResponse(updated);
    }

    public void delete(UUID id) {
        log.debug("Deleting raw material country origin with ID: {}", id);

        RawMaterialCountryOrigin entity = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.country.origin.not.found", id));

        repository.delete(entity);
        log.info("Raw material country origin deleted with ID: {}", id);
    }
}
