package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsClassification;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsClassificationRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsClassificationResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsClassificationRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsClassificationMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsClassificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class GhsClassificationService {

    private final GhsClassificationRepository repository;

    public GhsClassificationResponse create(CreateGhsClassificationRequest request) {
        log.debug("Creating GHS classification: {}", request.name());
        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Duplicate GHS classification name: {}", request.name());
            throw new DuplicateResourceException("exception.ghs.classification.duplicate.name", request.name());
        }
        GhsClassification saved = repository.save(GhsClassificationMapper.toEntity(request));
        log.info("GHS classification created with ID: {}", saved.getId());
        return GhsClassificationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsClassificationResponse findById(UUID id) {
        log.debug("Finding GHS classification by ID: {}", id);
        return GhsClassificationMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsClassificationResponse> findAll(Pageable pageable) {
        log.debug("Finding all GHS classifications");
        return repository.findAll(pageable).map(GhsClassificationMapper::toResponse);
    }

    public GhsClassificationResponse update(UUID id, UpdateGhsClassificationRequest request) {
        log.debug("Updating GHS classification with ID: {}", id);
        GhsClassification entity = getById(id);
        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                throw new DuplicateResourceException("exception.ghs.classification.duplicate.name", name);
            }
        });
        GhsClassificationMapper.updateEntity(entity, request);
        log.info("GHS classification updated with ID: {}", id);
        return GhsClassificationMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        log.debug("Deleting GHS classification with ID: {}", id);
        repository.delete(getById(id));
        log.info("GHS classification deleted with ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<GhsClassification> findAllByIds(List<UUID> ids) {
        return repository.findAllById(ids);
    }

    private GhsClassification getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.classification.not.found.by.id", id));
    }
}
