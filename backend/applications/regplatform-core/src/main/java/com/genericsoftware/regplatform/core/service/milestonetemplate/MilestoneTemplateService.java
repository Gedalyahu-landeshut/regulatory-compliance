package com.genericsoftware.regplatform.core.service.milestonetemplate;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplateStep;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.CreateMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateResponse;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateStepRequest;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.UpdateMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.milestonetemplate.MilestoneTemplateMapper;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.service.milestonelabel.MilestoneLabelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing MilestoneTemplate entities.
 *
 * <p>
 * Each step's label is resolved via {@link MilestoneLabelService#findOrCreateEntity}, so typing a new label name in the
 * template editor creates it in the shared library on the fly - the same autocomplete-with-create semantics as the
 * label pickers.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MilestoneTemplateService {

    private final MilestoneTemplateRepository repository;
    private final MilestoneLabelService milestoneLabelService;
    private final ProjectRepository projectRepository;

    public MilestoneTemplateResponse create(CreateMilestoneTemplateRequest request) {
        log.info("Creating new milestone template: {}", request.name());

        if (repository.existsByNameIgnoreCase(request.name())) {
            log.warn("Milestone template with name already exists: {}", request.name());
            throw new DuplicateResourceException("exception.milestone.template.name.already.exists", request.name());
        }

        MilestoneTemplate entity = MilestoneTemplate.builder().name(request.name()).build();
        entity.replaceSteps(toSteps(request.steps()));

        MilestoneTemplate saved = repository.save(entity);
        log.info("Milestone template created with ID: {}", saved.getId());
        return MilestoneTemplateMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public MilestoneTemplateResponse findById(UUID id) {
        return MilestoneTemplateMapper.toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public List<MilestoneTemplateResponse> findAll(boolean activeOnly) {
        List<MilestoneTemplate> entities = activeOnly ? repository.findAllByActiveTrue() : repository.findAll();
        return MilestoneTemplateMapper.toResponseList(entities);
    }

    /**
     * Returns the count of projects using each template, keyed by template ID.
     *
     * @return a map of template ID to project usage count
     */
    @Transactional(readOnly = true)
    public Map<UUID, Long> findUsageCounts() {
        return repository.findAll().stream().collect(Collectors.toMap(MilestoneTemplate::getId,
                template -> projectRepository.countBySourceTemplate_Id(template.getId())));
    }

    public MilestoneTemplateResponse update(UUID id, UpdateMilestoneTemplateRequest request) {
        log.info("Updating milestone template with ID: {}", id);

        MilestoneTemplate entity = getEntityById(id);

        request.name().ifPresent(name -> {
            if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                log.warn("Milestone template with name already exists: {}", name);
                throw new DuplicateResourceException("exception.milestone.template.name.already.exists", name);
            }
            entity.setName(name);
        });

        request.active().ifPresent(entity::setActive);
        request.steps().ifPresent(steps -> entity.replaceSteps(toSteps(steps)));

        MilestoneTemplate updated = repository.save(entity);
        log.info("Milestone template updated with ID: {}", id);
        return MilestoneTemplateMapper.toResponse(updated);
    }

    /**
     * Deletes a template, provided no project was created from it.
     *
     * @param id the template ID
     * @throws ResourceNotFoundException if the template does not exist
     * @throws ResourceInUseException if at least one project references this template
     */
    public void delete(UUID id) {
        log.info("Deleting milestone template with ID: {}", id);

        MilestoneTemplate entity = getEntityById(id);

        long usage = projectRepository.countBySourceTemplate_Id(id);
        if (usage > 0) {
            log.warn("Milestone template '{}' is in use by {} project(s) and cannot be deleted", entity.getName(),
                    usage);
            throw new ResourceInUseException("exception.milestone.template.in.use", entity.getName());
        }

        repository.deleteById(id);
        log.info("Milestone template deleted with ID: {}", id);
    }

    private List<MilestoneTemplateStep> toSteps(List<MilestoneTemplateStepRequest> stepRequests) {
        List<MilestoneTemplateStep> steps = new ArrayList<>();
        for (int i = 0; i < stepRequests.size(); i++) {
            MilestoneTemplateStepRequest stepRequest = stepRequests.get(i);
            milestoneLabelService.findOrCreateEntity(stepRequest.labelName());
            steps.add(MilestoneTemplateStep.builder().labelName(stepRequest.labelName()).sortOrder(i).build());
        }
        return steps;
    }

    private MilestoneTemplate getEntityById(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Milestone template not found with ID: {}", id);
            return new ResourceNotFoundException("exception.milestone.template.not.found.by.id", id);
        });
    }
}
