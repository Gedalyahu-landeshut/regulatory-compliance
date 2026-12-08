package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateRinseStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.RinseStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateRinseStatusRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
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
@DisplayName("RinseStatusService Unit Tests")
class RinseStatusServiceTest {

    @Mock
    private RinseStatusRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private RinseStatusService service;

    private UUID id;
    private RinseStatus entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = RinseStatus.builder().id(id).name("Leave-on").active(true).build();
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("Leave-on")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new CreateRinseStatusRequest("Leave-on")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create persists a new rinse status")
    void create_persists() {
        when(repository.existsByNameIgnoreCase("Leave-on")).thenReturn(false);
        when(repository.save(any(RinseStatus.class))).thenReturn(entity);

        RinseStatusResponse result = service.create(new CreateRinseStatusRequest("Leave-on"));

        assertThat(result.name()).isEqualTo("Leave-on");
    }

    @Test
    @DisplayName("delete rejects when in use")
    void delete_inUse() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countByRinseStatus_Id(id)).thenReturn(2L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes unused rinse status")
    void delete_success() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countByRinseStatus_Id(id)).thenReturn(0L);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("update changes name")
    void update_changesName() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("Rinse-off", id)).thenReturn(false);
        when(repository.save(any(RinseStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RinseStatusResponse result =
                service.update(id, new UpdateRinseStatusRequest(Optional.of("Rinse-off"), Optional.empty()));

        assertThat(result.name()).isEqualTo("Rinse-off");
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_duplicate() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameIgnoreCaseAndIdNot("Rinse-off", id)).thenReturn(true);

        assertThatThrownBy(
                () -> service.update(id, new UpdateRinseStatusRequest(Optional.of("Rinse-off"), Optional.empty())))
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
