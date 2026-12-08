package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsSignalWord;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsSignalWordRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsSignalWordResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsSignalWordRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsSignalWordMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsSignalWordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class GhsSignalWordService {

    private final GhsSignalWordRepository repository;

    public GhsSignalWordResponse create(CreateGhsSignalWordRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("exception.ghs.signal.word.duplicate.name", request.name());
        }
        GhsSignalWord saved = repository.save(GhsSignalWordMapper.toEntity(request));
        log.info("GHS signal word created with ID: {}", saved.getId());
        return GhsSignalWordMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsSignalWordResponse findById(UUID id) {
        return GhsSignalWordMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsSignalWordResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(GhsSignalWordMapper::toResponse);
    }

    public GhsSignalWordResponse update(UUID id, UpdateGhsSignalWordRequest request) {
        GhsSignalWord entity = getById(id);
        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                throw new DuplicateResourceException("exception.ghs.signal.word.duplicate.name", name);
            }
        });
        GhsSignalWordMapper.updateEntity(entity, request);
        return GhsSignalWordMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.delete(getById(id));
    }

    @Transactional(readOnly = true)
    public GhsSignalWord findEntityById(UUID id) {
        return getById(id);
    }

    private GhsSignalWord getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.signal.word.not.found.by.id", id));
    }
}
