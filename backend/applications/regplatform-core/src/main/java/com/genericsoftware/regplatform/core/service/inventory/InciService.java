package com.genericsoftware.regplatform.core.service.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.dto.inventory.inci.CreateInciRequest;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciUsageResponse;
import com.genericsoftware.regplatform.core.dto.inventory.inci.UpdateInciRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.inventory.InciMapper;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.specification.InciSpecification;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciSearchCriteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InciService {
    private final InciRepository inciRepository;

    public InciResponse create(CreateInciRequest request) {
        log.info("Creating INCI with name: {}", request.name());

        // Check for duplicates (case-insensitive)
        if (inciRepository.existsByNameIgnoreCase(request.name())) {
            log.warn("Duplicate INCI name: {}", request.name());
            throw new DuplicateResourceException("exception.duplicate.inci.name", request.name());
        }

        Inci inci = InciMapper.toEntity(request);
        Inci savedInci = inciRepository.save(inci);

        log.debug("INCI created: {}", savedInci.getId());
        return InciMapper.toResponse(savedInci);
    }

    @Transactional(readOnly = true)
    public InciResponse findById(UUID id) {
        return inciRepository.findById(id).map(InciMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.inci.not.found.by.id", id));
    }

    @Transactional(readOnly = true)
    public Page<InciResponse> findAll(Pageable pageable) {
        return inciRepository.findAll(pageable).map(InciMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<InciResponse> search(InciSearchCriteria criteria, Pageable pageable) {
        Specification<Inci> spec = InciSpecification.bySearchCriteria(criteria);
        return inciRepository.findAll(spec, pageable).map(InciMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<InciResponse> searchByName(String name, Pageable pageable) {
        log.debug("Searching INCIs by name: {}", name);
        Specification<Inci> spec = InciSpecification.byName(name);
        return inciRepository.findAll(spec, pageable).map(InciMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public InciUsageResponse checkUsage(UUID id) {
        Inci inci = inciRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.inci.not.found.by.id", id));

        boolean isUsed = inciRepository.isUsedInSubstances(id) || inciRepository.isUsedInSubstanceAliases(id);

        log.debug("INCI {} usage status: {}", id, isUsed);
        return new InciUsageResponse(isUsed);
    }

    public InciResponse update(UUID id, UpdateInciRequest request) {
        Inci inci = inciRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.inci.not.found.by.id", id));

        // Check if name is being updated and would conflict with another INCI (case-insensitive)
        request.name().ifPresent(newName -> {
            if (!newName.equalsIgnoreCase(inci.getName())
                    && inciRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
                log.warn("Attempt to update INCI {} to duplicate name: {}", id, newName);
                throw new DuplicateResourceException("exception.duplicate.inci.name", newName);
            }
        });

        Inci updatedInci = InciMapper.updateEntity(inci, request);
        Inci savedInci = inciRepository.save(updatedInci);
        return InciMapper.toResponse(savedInci);
    }

    public void delete(UUID id) {
        Inci inci = inciRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.inci.not.found.by.id", id));

        if (inciRepository.isUsedInSubstances(id) || inciRepository.isUsedInSubstanceAliases(id)) {
            log.warn("Cannot delete INCI {} - it is in use", id);
            throw new BusinessRuleException("exception.inci.cannot.be.deleted.in.use", inci.getName());
        }

        log.info("Deleting INCI: {}", id);
        inciRepository.deleteById(id);
    }
}
