package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsHCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsHCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsHCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsHCodeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsHCodeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsHCodeRepository;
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
public class GhsHCodeService {

    private final GhsHCodeRepository repository;

    public GhsHCodeResponse create(CreateGhsHCodeRequest request) {
        if (repository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("exception.ghs.h.code.duplicate.code", request.code());
        }
        GhsHCode saved = repository.save(GhsHCodeMapper.toEntity(request));
        log.info("GHS H code created with ID: {}", saved.getId());
        return GhsHCodeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsHCodeResponse findById(UUID id) {
        return GhsHCodeMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsHCodeResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(GhsHCodeMapper::toResponse);
    }

    public GhsHCodeResponse update(UUID id, UpdateGhsHCodeRequest request) {
        GhsHCode entity = getById(id);
        request.code().ifPresent(code -> {
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                throw new DuplicateResourceException("exception.ghs.h.code.duplicate.code", code);
            }
        });
        GhsHCodeMapper.updateEntity(entity, request);
        return GhsHCodeMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.delete(getById(id));
    }

    @Transactional(readOnly = true)
    public List<GhsHCode> findAllByIds(List<UUID> ids) {
        return repository.findAllById(ids);
    }

    private GhsHCode getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.h.code.not.found.by.id", id));
    }
}
