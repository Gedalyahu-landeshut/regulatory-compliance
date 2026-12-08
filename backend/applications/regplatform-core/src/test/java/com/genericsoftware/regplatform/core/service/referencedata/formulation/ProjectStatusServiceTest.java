package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateProjectStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateProjectStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectStatusService Unit Tests")
class ProjectStatusServiceTest {

    @Mock
    private ProjectStatusRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectStatusService service;

    private UUID id;
    private ProjectStatus entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = ProjectStatus.builder().id(id).name("In Progress").color("#2563eb").active(true).build();
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("In Progress")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new CreateProjectStatusRequest("In Progress", "#2563eb")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_duplicate() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("On Hold", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id,
                new UpdateProjectStatusRequest(Optional.of("On Hold"), Optional.empty(), Optional.empty())))
                        .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete rejects when in use")
    void delete_inUse() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countByProjectStatus_Id(id)).thenReturn(3L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes unused project status")
    void delete_success() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countByProjectStatus_Id(id)).thenReturn(0L);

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
