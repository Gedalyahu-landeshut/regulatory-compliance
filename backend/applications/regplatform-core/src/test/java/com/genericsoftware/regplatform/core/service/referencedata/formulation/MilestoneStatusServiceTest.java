package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateMilestoneStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.MilestoneStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateMilestoneStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.MilestoneStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MilestoneStatusService Unit Tests")
class MilestoneStatusServiceTest {

    @Mock
    private MilestoneStatusRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private MilestoneStatusService service;

    private UUID id;
    private MilestoneStatus entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = MilestoneStatus.builder().id(id).name("Pending").active(true).build();
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("Pending")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new CreateMilestoneStatusRequest("Pending")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create persists a new milestone status")
    void create_persists() {
        when(repository.existsByNameIgnoreCase("Pending")).thenReturn(false);
        when(repository.save(any(MilestoneStatus.class))).thenReturn(entity);

        MilestoneStatusResponse result = service.create(new CreateMilestoneStatusRequest("Pending"));

        assertThat(result.name()).isEqualTo("Pending");
    }

    @Test
    @DisplayName("delete rejects when in use")
    void delete_inUse() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countMilestonesByMilestoneStatus_Id(id)).thenReturn(4L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes unused milestone status")
    void delete_success() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countMilestonesByMilestoneStatus_Id(id)).thenReturn(0L);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("update changes name")
    void update_changesName() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("In Progress", id)).thenReturn(false);
        when(repository.save(any(MilestoneStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MilestoneStatusResponse result =
                service.update(id, new UpdateMilestoneStatusRequest(Optional.of("In Progress"), Optional.empty()));

        assertThat(result.name()).isEqualTo("In Progress");
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_duplicate() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("In Progress", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id,
                new UpdateMilestoneStatusRequest(Optional.of("In Progress"), Optional.empty())))
                        .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when not found")
    void findById_notFound() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }
}
