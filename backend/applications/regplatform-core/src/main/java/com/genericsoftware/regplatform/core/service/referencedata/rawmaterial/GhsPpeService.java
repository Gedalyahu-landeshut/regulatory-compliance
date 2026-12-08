package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPpe;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateGhsPpeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.GhsPpeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateGhsPpeRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.GhsPpeMapper;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.GhsPpeRepository;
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
public class GhsPpeService {

    private static final Set<String> ALLOWED_PICTOGRAM_TYPES =
            Set.of("image/png", "image/jpeg", "image/svg+xml", "image/x-eps", "application/postscript");
    private static final long MAX_PICTOGRAM_SIZE_BYTES = 5L * 1024 * 1024;

    private final GhsPpeRepository repository;
    private final DocumentCoreService documentCoreService;

    public GhsPpeResponse create(CreateGhsPpeRequest request) {
        if (repository.existsByDescriptionIgnoreCase(request.description())) {
            throw new DuplicateResourceException("exception.ghs.ppe.duplicate.description", request.description());
        }
        GhsPpe saved = repository.save(GhsPpeMapper.toEntity(request));
        log.info("GHS PPE created with ID: {}", saved.getId());
        return GhsPpeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GhsPpeResponse findById(UUID id) {
        return GhsPpeMapper.toResponse(getById(id));
    }

    @Transactional(readOnly = true)
    public Page<GhsPpeResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(GhsPpeMapper::toResponse);
    }

    public GhsPpeResponse update(UUID id, UpdateGhsPpeRequest request) {
        GhsPpe entity = getById(id);
        request.description().ifPresent(desc -> {
            if (repository.existsByDescriptionIgnoreCaseAndIdNot(desc, id)) {
                throw new DuplicateResourceException("exception.ghs.ppe.duplicate.description", desc);
            }
        });
        GhsPpeMapper.updateEntity(entity, request);
        return GhsPpeMapper.toResponse(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.delete(getById(id));
    }

    public GhsPpeResponse uploadPictogram(UUID id, MultipartFile file) throws IOException {
        log.info("Uploading pictogram for GHS PPE: {}", id);
        validatePictogramFile(file);
        GhsPpe entity = getById(id);
        UUID previousDocId = entity.getPictogramDocumentId();
        DocumentCore document = documentCoreService.createDocument("ghs-ppe-" + id + "-pictogram", null, file);
        entity.setPictogramDocumentId(document.getId());
        GhsPpe saved = repository.save(entity);
        if (previousDocId != null) {
            deletePictogramDocumentQuietly(previousDocId);
        }
        return GhsPpeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Resource downloadPictogram(UUID id) throws IOException {
        GhsPpe entity = getById(id);
        if (entity.getPictogramDocumentId() == null) {
            throw new ResourceNotFoundException("exception.ghs.ppe.pictogram.not.found", id);
        }
        return documentCoreService.loadFileContentAsResource(entity.getPictogramDocumentId());
    }

    @Transactional(readOnly = true)
    public String getPictogramMimeType(UUID id) {
        GhsPpe entity = getById(id);
        if (entity.getPictogramDocumentId() == null) {
            throw new ResourceNotFoundException("exception.ghs.ppe.pictogram.not.found", id);
        }
        return documentCoreService.findById(entity.getPictogramDocumentId()).getMimeType();
    }

    public void deletePictogram(UUID id) throws IOException {
        GhsPpe entity = getById(id);
        UUID docId = entity.getPictogramDocumentId();
        if (docId == null) {
            return;
        }
        entity.setPictogramDocumentId(null);
        repository.save(entity);
        documentCoreService.deleteDocument(docId);
    }

    @Transactional(readOnly = true)
    public List<GhsPpe> findAllByIds(List<UUID> ids) {
        return repository.findAllById(ids);
    }

    private GhsPpe getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.ghs.ppe.not.found.by.id", id));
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
