package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsPCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsPCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsPCodeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsPCodeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsPCodeRepository;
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
public class GhsPCodeService {

    private final GhsPCodeRepository repository;

    public GhsPCodeResponse create(CreateGhsPCodeRequest request) {
        if (repository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("exception.ghs.p.code.duplicate.code", request.code());
        }
        GhsPCode saved = repository.save(GhsPCodeMapper.toEntity(request));
        log.info("GHS P code created with ID: {}", saved.getId());
        return GhsPCodeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsPCodeResponse findById(UUID id) {
        return GhsPCodeMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsPCodeResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(GhsPCodeMapper::toResponse);
    }

    public GhsPCodeResponse update(UUID id, UpdateGhsPCodeRequest request) {
        GhsPCode entity = getById(id);
        request.code().ifPresent(code -> {
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                throw new DuplicateResourceException("exception.ghs.p.code.duplicate.code", code);
            }
        });
        GhsPCodeMapper.updateEntity(entity, request);
        return GhsPCodeMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.delete(getById(id));
    }

    @Transactional(readOnly = true)
    public List<GhsPCode> findAllByIds(List<UUID> ids) {
        return repository.findAllById(ids);
    }

    private GhsPCode getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.p.code.not.found.by.id", id));
    }
}
