package com.genericsoftware.regplatform.core.service.milestonelabel;

import com.genericsoftware.regplatform.core.domain.milestonelabel.MilestoneLabel;
import com.genericsoftware.regplatform.core.dto.milestonelabel.CreateMilestoneLabelRequest;
import com.genericsoftware.regplatform.core.dto.milestonelabel.MilestoneLabelResponse;
import com.genericsoftware.regplatform.core.dto.milestonelabel.UpdateMilestoneLabelRequest;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.milestonelabel.MilestoneLabelRepository;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateRepository;
import com.genericsoftware.regplatform.core.repository.milestonetemplate.MilestoneTemplateStepRepository;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MilestoneLabelService Unit Tests")
class MilestoneLabelServiceTest {

    @Mock
    private MilestoneLabelRepository repository;

    @Mock
    private MilestoneTemplateRepository milestoneTemplateRepository;

    @Mock
    private MilestoneTemplateStepRepository milestoneTemplateStepRepository;

    @InjectMocks
    private MilestoneLabelService service;

    private UUID id;
    private MilestoneLabel entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = MilestoneLabel.builder().id(id).name("Brief received").build();
    }

    @Test
    @DisplayName("findOrCreate returns existing label on case-insensitive match")
    void findOrCreate_returnsExisting_when_caseInsensitiveMatch() {
        when(repository.findByNameIgnoreCase("brief received")).thenReturn(Optional.of(entity));

        MilestoneLabelResponse result = service.findOrCreate(new CreateMilestoneLabelRequest("brief received"));

        assertThat(result.id()).isEqualTo(id);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findOrCreate creates a new label when no match exists")
    void findOrCreate_createsNew_when_noMatch() {
        when(repository.findByNameIgnoreCase("New Label")).thenReturn(Optional.empty());
        when(repository.save(any(MilestoneLabel.class))).thenAnswer(invocation -> {
            MilestoneLabel toSave = invocation.getArgument(0);
            toSave.setId(UUID.randomUUID());
            return toSave;
        });

        MilestoneLabelResponse result = service.findOrCreate(new CreateMilestoneLabelRequest("New Label"));

        assertThat(result.name()).isEqualTo("New Label");
        verify(repository).save(any(MilestoneLabel.class));
    }

    @Test
    @DisplayName("rename propagates to milestone template steps and updates the label")
    void rename_propagatesToSteps_and_updatesLabel() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(milestoneTemplateStepRepository.renameLabelInSteps("Brief received", "Brief Received")).thenReturn(2);
        when(repository.save(any(MilestoneLabel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MilestoneLabelResponse result =
                service.rename(id, new UpdateMilestoneLabelRequest("Brief Received", Optional.empty()));

        assertThat(result.name()).isEqualTo("Brief Received");
        verify(milestoneTemplateStepRepository).renameLabelInSteps("Brief received", "Brief Received");
    }

    @Test
    @DisplayName("rename toggles active without propagating a rename when name is unchanged")
    void rename_togglesActive_when_nameUnchanged() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(any(MilestoneLabel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MilestoneLabelResponse result =
                service.rename(id, new UpdateMilestoneLabelRequest("Brief received", Optional.of(false)));

        assertThat(result.active()).isFalse();
        verify(milestoneTemplateStepRepository, never()).renameLabelInSteps(anyString(), anyString());
    }

    @Test
    @DisplayName("delete rejects when label is used by an active template")
    void delete_rejectsWhenActiveTemplateUsage() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(milestoneTemplateRepository.countActiveTemplatesUsingLabel("Brief received")).thenReturn(1L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete succeeds when label is not used by any active template")
    void delete_succeedsWhenUnused() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(milestoneTemplateRepository.countActiveTemplatesUsingLabel("Brief received")).thenReturn(0L);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when not found")
    void findById_notFound() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("search returns all labels when search text is blank")
    void search_returnsAll_when_blank() {
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of(entity));

        List<MilestoneLabelResponse> result = service.search("  ", false);

        assertThat(result).hasSize(1);
        verify(repository, never()).findByNameContainingIgnoreCaseOrderByNameAsc(anyString());
    }

    @Test
    @DisplayName("search filters by name when search text is provided")
    void search_filtersByName_when_provided() {
        when(repository.findByNameContainingIgnoreCaseOrderByNameAsc("brief")).thenReturn(List.of(entity));

        List<MilestoneLabelResponse> result = service.search("brief", false);

        assertThat(result).hasSize(1);
        verify(repository, times(1)).findByNameContainingIgnoreCaseOrderByNameAsc("brief");
    }

    @Test
    @DisplayName("search with activeOnly returns only active labels when search text is blank")
    void search_returnsOnlyActive_when_activeOnlyAndBlank() {
        when(repository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(entity));

        List<MilestoneLabelResponse> result = service.search(null, true);

        assertThat(result).hasSize(1);
        verify(repository, never()).findAllByOrderByNameAsc();
    }

    @Test
    @DisplayName("search with activeOnly filters by name among active labels")
    void search_filtersActiveByName_when_activeOnlyAndProvided() {
        when(repository.findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc("brief")).thenReturn(List.of(entity));

        List<MilestoneLabelResponse> result = service.search("brief", true);

        assertThat(result).hasSize(1);
        verify(repository, times(1)).findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc("brief");
    }
}
