package com.genericsoftware.regplatform.core.service.milestonetemplate;

import com.genericsoftware.regplatform.core.domain.milestonelabel.MilestoneLabel;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplateStep;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.CreateMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateResponse;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.MilestoneTemplateStepRequest;
import com.genericsoftware.regplatform.core.dto.milestonetemplate.UpdateMilestoneTemplateRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.service.milestonelabel.MilestoneLabelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MilestoneTemplateService Unit Tests")
class MilestoneTemplateServiceTest {

    @Mock
    private MilestoneTemplateRepository repository;

    @Mock
    private MilestoneLabelService milestoneLabelService;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private MilestoneTemplateService service;

    private UUID id;
    private MilestoneTemplate entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = MilestoneTemplate.builder().id(id).name("Standard").active(true).build();
        entity.replaceSteps(List.of(MilestoneTemplateStep.builder().labelName("Brief received").sortOrder(0).build(),
                MilestoneTemplateStep.builder().labelName("Formula approved").sortOrder(1).build()));
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("Standard")).thenReturn(true);

        assertThatThrownBy(() -> service.create(
                new CreateMilestoneTemplateRequest("Standard", List.of(new MilestoneTemplateStepRequest("Step 1")))))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create resolves each step's label via findOrCreateEntity and assigns sequential sort order")
    void create_resolvesStepLabels_and_assignsSortOrder() {
        when(repository.existsByNameIgnoreCase("Standard")).thenReturn(false);
        when(milestoneLabelService.findOrCreateEntity(anyString()))
                .thenReturn(MilestoneLabel.builder().id(UUID.randomUUID()).name("x").build());
        when(repository.save(any(MilestoneTemplate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MilestoneTemplateResponse result = service.create(new CreateMilestoneTemplateRequest("Standard",
                List.of(new MilestoneTemplateStepRequest("Brief received"),
                        new MilestoneTemplateStepRequest("Formula approved"))));

        assertThat(result.steps()).hasSize(2);
        assertThat(result.steps().get(0).sortOrder()).isZero();
        assertThat(result.steps().get(1).sortOrder()).isEqualTo(1);
        verify(milestoneLabelService).findOrCreateEntity("Brief received");
        verify(milestoneLabelService).findOrCreateEntity("Formula approved");
    }

    @Test
    @DisplayName("update replaces steps wholesale when steps are provided")
    void update_replacesSteps_when_provided() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(milestoneLabelService.findOrCreateEntity(anyString()))
                .thenReturn(MilestoneLabel.builder().id(UUID.randomUUID()).name("x").build());
        when(repository.save(any(MilestoneTemplate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MilestoneTemplateResponse result = service.update(id,
                new UpdateMilestoneTemplateRequest(Optional.empty(), Optional.empty(),
                        Optional.of(List.of(new MilestoneTemplateStepRequest("Only step")))));

        assertThat(result.steps()).hasSize(1);
        assertThat(result.steps().get(0).labelName()).isEqualTo("Only step");
    }

    @Test
    @DisplayName("delete rejects when referenced by a project")
    void delete_rejectsWhenProjectUsage() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countBySourceTemplate_Id(id)).thenReturn(1L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete succeeds when not referenced by any project")
    void delete_succeedsWhenUnused() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countBySourceTemplate_Id(id)).thenReturn(0L);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when not found")
    void findById_notFound() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }
}
