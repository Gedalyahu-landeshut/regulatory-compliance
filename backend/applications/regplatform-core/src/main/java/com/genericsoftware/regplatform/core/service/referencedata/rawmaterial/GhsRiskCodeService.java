package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsRiskCode;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsRiskCodeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsRiskCodeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsRiskCodeRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsRiskCodeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsRiskCodeRepository;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class GhsRiskCodeService {

    private static final Set<String> ALLOWED_PICTOGRAM_TYPES =
            Set.of("image/png", "image/jpeg", "image/svg+xml", "image/x-eps", "application/postscript");
    private static final long MAX_PICTOGRAM_SIZE_BYTES = 5L * 1024 * 1024;

    private final GhsRiskCodeRepository repository;
    private final DocumentCoreService documentCoreService;

    public GhsRiskCodeResponse create(CreateGhsRiskCodeRequest request) {
        log.debug("Creating GHS risk code: {}", request.code());
        if (repository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("exception.ghs.risk.code.duplicate.code", request.code());
        }
        GhsRiskCode saved = repository.save(GhsRiskCodeMapper.toEntity(request));
        log.info("GHS risk code created with ID: {}", saved.getId());
        return GhsRiskCodeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsRiskCodeResponse findById(UUID id) {
        return GhsRiskCodeMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsRiskCodeResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(GhsRiskCodeMapper::toResponse);
    }

    public GhsRiskCodeResponse update(UUID id, UpdateGhsRiskCodeRequest request) {
        GhsRiskCode entity = getById(id);
        request.code().ifPresent(code -> {
            if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
                throw new DuplicateResourceException("exception.ghs.risk.code.duplicate.code", code);
            }
        });
        GhsRiskCodeMapper.updateEntity(entity, request);
        return GhsRiskCodeMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.delete(getById(id));
    }

    public GhsRiskCodeResponse uploadPictogram(UUID id, MultipartFile file) throws IOException {
        log.info("Uploading pictogram for GHS risk code: {}", id);
        validatePictogramFile(file);
        GhsRiskCode entity = getById(id);
        UUID previousDocId = entity.getPictogramDocumentId();
        DocumentCore document = documentCoreService.createDocument("ghs-risk-code-" + id + "-pictogram", null, file);
        entity.setPictogramDocumentId(document.getId());
        GhsRiskCode saved = repository.save(entity);
        if (previousDocId != null) {
            deletePictogramDocumentQuietly(previousDocId);
        }
        return GhsRiskCodeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Resource downloadPictogram(UUID id) throws IOException {
        GhsRiskCode entity = getById(id);
        if (entity.getPictogramDocumentId() == null) {
            throw new ResourceNotFoundException("exception.ghs.risk.code.pictogram.not.found", id);
        }
        return documentCoreService.loadFileContentAsResource(entity.getPictogramDocumentId());
    }

    @Transactional(readOnly = true)
    public String getPictogramMimeType(UUID id) {
        GhsRiskCode entity = getById(id);
        if (entity.getPictogramDocumentId() == null) {
            throw new ResourceNotFoundException("exception.ghs.risk.code.pictogram.not.found", id);
        }
        return documentCoreService.findById(entity.getPictogramDocumentId()).getMimeType();
    }

    public void deletePictogram(UUID id) throws IOException {
        GhsRiskCode entity = getById(id);
        UUID docId = entity.getPictogramDocumentId();
        if (docId == null) {
            return;
        }
        entity.setPictogramDocumentId(null);
        repository.save(entity);
        documentCoreService.deleteDocument(docId);
    }

    @Transactional(readOnly = true)
    public List<GhsRiskCode> findAllByIds(List<UUID> ids) {
        return repository.findAllById(ids);
    }

    private GhsRiskCode getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.risk.code.not.found.by.id", id));
    }

    private void validatePictogramFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("exception.ghs.pictogram.empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_PICTOGRAM_TYPES.contains(contentType)) {
            throw new BusinessRuleException("exception.ghs.pictogram.invalid.content.type", contentType);
        }
        if (file.getSize() > MAX_PICTOGRAM_SIZE_BYTES) {
            throw new BusinessRuleException("exception.ghs.pictogram.too.large",
                    MAX_PICTOGRAM_SIZE_BYTES / (1024 * 1024));
        }
    }

    private void deletePictogramDocumentQuietly(UUID docId) {
        try {
            documentCoreService.deleteDocument(docId);
        } catch (Exception e) {
            log.warn("Failed to delete old pictogram document {}: {}", docId, e.getMessage());
        }
    }
}
