package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialGhsRisk;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsClassification;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsEuhCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsRiskCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsSignalWord;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialGhsRiskRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialGhsRiskResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialGhsRiskRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialGhsRiskMapper;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialGhsRiskRepository;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsClassificationService;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsEuhCodeService;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsPCodeService;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsRiskCodeService;
import com.genericsoftware.regplatform.core.service.referencedata.rawmaterial.GhsSignalWordService;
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
public class RawMaterialGhsRiskService {

    private final RawMaterialGhsRiskRepository repository;
    private final GhsSignalWordService signalWordService;
    private final GhsClassificationService classificationService;
    private final GhsRiskCodeService riskCodeService;
    private final GhsEuhCodeService euhCodeService;
    private final GhsPCodeService pCodeService;

    public RawMaterialGhsRiskResponse create(UUID rawMaterialId, CreateRawMaterialGhsRiskRequest request) {
        if (repository.existsByRawMaterialId(rawMaterialId)) {
            throw new DuplicateResourceException("exception.ghs.risk.duplicate", rawMaterialId);
        }
        GhsSignalWord signalWord =
                request.signalWordId() != null ? signalWordService.findEntityById(request.signalWordId()) : null;
        RawMaterialGhsRisk entity = RawMaterialGhsRisk.builder().rawMaterialId(rawMaterialId).signalWord(signalWord)
                .comment(request.comment()).classifications(resolveClassifications(request.classificationIds()))
                .riskCodes(resolveRiskCodes(request.riskCodeIds())).euhCodes(resolveEuhCodes(request.euhCodeIds()))
                .pCodes(resolvePCodes(request.pCodeIds())).build();
        RawMaterialGhsRisk saved = repository.save(entity);
        log.info("GHS risk data created for raw material: {}", rawMaterialId);
        return RawMaterialGhsRiskMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RawMaterialGhsRiskResponse findByRawMaterialId(UUID rawMaterialId) {
        return RawMaterialGhsRiskMapper.toResponse(getByRawMaterialId(rawMaterialId));
    }

    public RawMaterialGhsRiskResponse update(UUID rawMaterialId, UpdateRawMaterialGhsRiskRequest request) {
        RawMaterialGhsRisk entity = getByRawMaterialId(rawMaterialId);
        GhsSignalWord signalWord = request.signalWordId()
                .map(id -> id != null ? signalWordService.findEntityById(id) : null).orElse(entity.getSignalWord());
        Set<GhsClassification> classifications =
                request.classificationIds().map(this::resolveClassifications).orElse(null);
        Set<GhsRiskCode> riskCodes = request.riskCodeIds().map(this::resolveRiskCodes).orElse(null);
        Set<GhsEuhCode> euhCodes = request.euhCodeIds().map(this::resolveEuhCodes).orElse(null);
        Set<GhsPCode> pCodes = request.pCodeIds().map(this::resolvePCodes).orElse(null);
        RawMaterialGhsRiskMapper.updateEntity(entity, request, signalWord, classifications, riskCodes, euhCodes,
                pCodes);
        return RawMaterialGhsRiskMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID rawMaterialId) {
        repository.delete(getByRawMaterialId(rawMaterialId));
    }

    private RawMaterialGhsRisk getByRawMaterialId(UUID rawMaterialId) {
        return repository.findById(rawMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.risk.not.found", rawMaterialId));
    }

    private Set<GhsClassification> resolveClassifications(List<UUID> ids) {
        if (ids == null || ids.isEmpty())
            return new HashSet<>();
        return new HashSet<>(classificationService.findAllByIds(ids));
    }

    private Set<GhsRiskCode> resolveRiskCodes(List<UUID> ids) {
        if (ids == null || ids.isEmpty())
            return new HashSet<>();
        return new HashSet<>(riskCodeService.findAllByIds(ids));
    }

    private Set<GhsEuhCode> resolveEuhCodes(List<UUID> ids) {
        if (ids == null || ids.isEmpty())
            return new HashSet<>();
        return new HashSet<>(euhCodeService.findAllByIds(ids));
    }

    private Set<GhsPCode> resolvePCodes(List<UUID> ids) {
        if (ids == null || ids.isEmpty())
            return new HashSet<>();
        return new HashSet<>(pCodeService.findAllByIds(ids));
    }
}
