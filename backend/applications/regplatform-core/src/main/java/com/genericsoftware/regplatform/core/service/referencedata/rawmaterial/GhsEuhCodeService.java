package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsEuhCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsEuhCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsEuhCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsEuhCodeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsEuhCodeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsEuhCodeRepository;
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
public class GhsEuhCodeService {

    private final GhsEuhCodeRepository repository;

    public GhsEuhCodeResponse create(CreateGhsEuhCodeRequest request) {
        if (repository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("exception.ghs.euh.code.duplicate.code", request.code());
        }
        GhsEuhCode saved = repository.save(GhsEuhCodeMapper.toEntity(request));
        log.info("GHS EUH code created with ID: {}", saved.getId());
        return GhsEuhCodeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsEuhCodeResponse findById(UUID id) {
        return GhsEuhCodeMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsEuhCodeResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(GhsEuhCodeMapper::toResponse);
    }

    public GhsEuhCodeResponse update(UUID id, UpdateGhsEuhCodeRequest request) {
        GhsEuhCode entity = getById(id);
        request.code().ifPresent(code -> {
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                throw new DuplicateResourceException("exception.ghs.euh.code.duplicate.code", code);
            }
        });
        GhsEuhCodeMapper.updateEntity(entity, request);
        return GhsEuhCodeMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.delete(getById(id));
    }

    @Transactional(readOnly = true)
    public List<GhsEuhCode> findAllByIds(List<UUID> ids) {
        return repository.findAllById(ids);
    }

    private GhsEuhCode getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.euh.code.not.found.by.id", id));
    }
}
