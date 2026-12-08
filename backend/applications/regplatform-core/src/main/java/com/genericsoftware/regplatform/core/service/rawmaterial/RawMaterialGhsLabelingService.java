package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialGhsLabeling;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsHCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPpe;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialGhsLabelingRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialGhsLabelingResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialGhsLabelingRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialGhsLabelingMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialGhsLabelingRepository;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsHCodeService;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsPpeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialGhsLabelingService {

    private final RawMaterialGhsLabelingRepository repository;
    private final GhsHCodeService hCodeService;
    private final GhsPpeService ppeService;

    public RawMaterialGhsLabelingResponse create(UUID rawMaterialId, CreateRawMaterialGhsLabelingRequest request) {
        if (repository.existsByRawMaterialId(rawMaterialId)) {
            throw new DuplicateResourceException("exception.ghs.labeling.duplicate", rawMaterialId);
        }
        RawMaterialGhsLabeling entity = RawMaterialGhsLabeling.builder().rawMaterialId(rawMaterialId)
                .hCodes(resolveHCodes(request.hCodeIds())).ppe(resolvePpe(request.ppeIds())).build();
        RawMaterialGhsLabeling saved = repository.save(entity);
        log.info("GHS labeling data created for raw material: {}", rawMaterialId);
        return RawMaterialGhsLabelingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RawMaterialGhsLabelingResponse findByRawMaterialId(UUID rawMaterialId) {
        return RawMaterialGhsLabelingMapper.toResponse(getByRawMaterialId(rawMaterialId));
    }

    public RawMaterialGhsLabelingResponse update(UUID rawMaterialId, UpdateRawMaterialGhsLabelingRequest request) {
        RawMaterialGhsLabeling entity = getByRawMaterialId(rawMaterialId);
        Set<GhsHCode> hCodes = request.hCodeIds().map(this::resolveHCodes).orElse(null);
        Set<GhsPpe> ppe = request.ppeIds().map(this::resolvePpe).orElse(null);
        RawMaterialGhsLabelingMapper.updateEntity(entity, request, hCodes, ppe);
        return RawMaterialGhsLabelingMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID rawMaterialId) {
        repository.delete(getByRawMaterialId(rawMaterialId));
    }

    private RawMaterialGhsLabeling getByRawMaterialId(UUID rawMaterialId) {
        return repository.findById(rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.labeling.not.found", rawMaterialId));
    }

    private Set<GhsHCode> resolveHCodes(List<UUID> ids) {
        if (ids == null || ids.isEmpty())
            return new HashSet<>();
        return new HashSet<>(hCodeService.findAllByIds(ids));
    }

    private Set<GhsPpe> resolvePpe(List<UUID> ids) {
        if (ids == null || ids.isEmpty())
            return new HashSet<>();
        return new HashSet<>(ppeService.findAllByIds(ids));
    }
}
