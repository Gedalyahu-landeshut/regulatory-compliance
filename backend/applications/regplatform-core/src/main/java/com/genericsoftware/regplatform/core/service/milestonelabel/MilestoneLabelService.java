package com.genericsoftware.regplatform.core.service.milestonelabel;

import com.genericsoftware.regplatform.core.domain.milestonelabel.MilestoneLabel;
import com.genericsoftware.regplatform.core.dto.milestonelabel.CreateMilestoneLabelRequest;
import com.genericsoftware.regplatform.core.dto.milestonelabel.MilestoneLabelResponse;
import com.genericsoftware.regplatform.core.dto.milestonelabel.UpdateMilestoneLabelRequest;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.milestonelabel.MilestoneLabelMapper;
import com.genericsoftware.regplatform.core.repository.milestonelabel.MilestoneLabelRepository;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateStepRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing MilestoneLabel entities (MP-642).
 *
 * <p>
 * Unlike other reference data, labels can be created on the fly by both admins and standard users (via the autocomplete
 * pickers in the template editor and the project milestone table), so {@link #findOrCreate} is the primary entry point
 * rather than a strict {@code create} that rejects duplicates.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MilestoneLabelService {

    private final MilestoneLabelRepository repository;
    private final MilestoneTemplateRepository milestoneTemplateRepository;
    private final MilestoneTemplateStepRepository milestoneTemplateStepRepository;

    /**
     * Finds an existing label by case-insensitive name match, or creates one.
     *
     * @param request the create request
     * @return the resolved label response (existing or newly created)
     */
    public MilestoneLabelResponse findOrCreate(CreateMilestoneLabelRequest request) {
        return MilestoneLabelMapper.toResponse(findOrCreateEntity(request.name()));
    }

    /**
     * Finds an existing label entity by case-insensitive name match, or creates one.
     *
     * <p>
     * Used directly by {@code MilestoneTemplateService} and the future project-milestone service, which need the entity
     * (not just the response DTO) to link against.
     *
     * @param name the label name
     * @return the resolved label entity (existing or newly created and persisted)
     */
    public MilestoneLabel findOrCreateEntity(String name) {
        return repository.findByNameIgnoreCase(name).orElseGet(() -> {
            log.info("Creating new milestone label: {}", name);
            return repository.save(MilestoneLabel.builder().name(name).build());
        });
    }

    @Transactional(readOnly = true)
    public MilestoneLabelResponse findById(UUID id) {
        return MilestoneLabelMapper.toResponse(getEntityById(id));
    }

    /**
     * Searches labels by name.
     *
     * @param search the search text, nullable
     * @param activeOnly when true, only active labels are returned (used by the autocomplete pickers); the admin table
     * passes false to see both active and inactive labels
     * @return the matching labels, ordered by name
     */
    @Transactional(readOnly = true)
    public List<MilestoneLabelResponse> search(String search, boolean activeOnly) {
        boolean hasSearch = search != null && !search.isBlank();
        List<MilestoneLabel> entities;
        if (activeOnly) {
            entities = hasSearch ? repository.findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(search)
                    : repository.findByActiveTrueOrderByNameAsc();
        } else {
            entities = hasSearch ? repository.findByNameContainingIgnoreCaseOrderByNameAsc(search)
                    : repository.findAllByOrderByNameAsc();
        }
        return MilestoneLabelMapper.toResponseList(entities);
    }

    /**
     * Returns the count of active templates using each label, keyed by label ID.
     *
     * @return a map of label ID to active-template usage count
     */
    @Transactional(readOnly = true)
    public Map<UUID, Long> findUsageCounts() {
        List<MilestoneLabel> all = repository.findAll();
        return all.stream().collect(Collectors.toMap(MilestoneLabel::getId,
                label -> milestoneTemplateRepository.countActiveTemplatesUsingLabel(label.getName())));
    }

    /**
     * Renames a label (propagating the new name to every milestone template step that references it) and/or toggles its
     * {@code active} flag.
     *
     * <p>
     * Per the MP-642 spec, renaming never touches already-created project milestones, which store an independent text
     * copy of the label name taken at creation time.
     *
     * @param id the label ID
     * @param request the update request
     * @return the updated label response
     * @throws ResourceNotFoundException if the label does not exist
     */
    public MilestoneLabelResponse rename(UUID id, UpdateMilestoneLabelRequest request) {
        log.info("Updating milestone label {}: name={}", id, request.name());

        MilestoneLabel entity = getEntityById(id);
        String oldName = entity.getName();

        if (!oldName.equals(request.name())) {
            int updatedSteps = milestoneTemplateStepRepository.renameLabelInSteps(oldName, request.name());
            log.info("Propagated milestone label rename to {} template step(s)", updatedSteps);
        }

        entity.setName(request.name());
        request.active().ifPresent(entity::setActive);
        MilestoneLabel saved = repository.save(entity);
        return MilestoneLabelMapper.toResponse(saved);
    }

    /**
     * Deletes a label, provided it is not used by any active milestone template.
     *
     * @param id the label ID
     * @throws ResourceNotFoundException if the label does not exist
     * @throws ResourceInUseException if the label is used by at least one active template
     */
    public void delete(UUID id) {
        log.info("Deleting milestone label with ID: {}", id);

        MilestoneLabel entity = getEntityById(id);

        long activeUsage = milestoneTemplateRepository.countActiveTemplatesUsingLabel(entity.getName());
        if (activeUsage > 0) {
            log.warn("Milestone label '{}' is in use by {} active template(s) and cannot be deleted", entity.getName(),
                    activeUsage);
            throw new ResourceInUseException("exception.milestone.label.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Milestone label deleted with ID: {}", id);
    }

    private MilestoneLabel getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Milestone label not found with ID: {}", id);
            return new ResourceNotFoundException("exception.milestone.label.not.found.by.id", id);
        });
    }
}
