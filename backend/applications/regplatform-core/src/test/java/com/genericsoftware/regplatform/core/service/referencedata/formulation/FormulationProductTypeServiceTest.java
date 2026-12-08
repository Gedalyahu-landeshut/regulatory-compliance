package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulationProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulationProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulationProductTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulationProductTypeRepository;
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
@DisplayName("FormulationProductTypeService Unit Tests")
class FormulationProductTypeServiceTest {

    @Mock
    private FormulationProductTypeRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private FormulationProductTypeService service;

    private UUID id;
    private FormulationProductType entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = FormulationProductType.builder().id(id).name("Mascara").galenicCode("MA").active(true).build();
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicate() {
        when(repository.existsByNameIgnoreCase("Mascara")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new CreateFormulationProductTypeRequest("Mascara", "MA")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create persists galenic code")
    void create_persistsGalenicCode() {
        when(repository.existsByNameIgnoreCase("Mascara")).thenReturn(false);
        when(repository.save(any(FormulationProductType.class))).thenReturn(entity);

        FormulationProductTypeResponse result = service.create(new CreateFormulationProductTypeRequest("Mascara", "MA"));

        assertThat(result.galenicCode()).isEqualTo("MA");
    }

    @Test
    @DisplayName("delete rejects when in use")
    void delete_inUse() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countByFormulationProductType_Id(id)).thenReturn(2L);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes unused product type")
    void delete_success() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(projectRepository.countByFormulationProductType_Id(id)).thenReturn(0L);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("update changes galenic code")
    void update_changesGalenicCode() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(any(FormulationProductType.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FormulationProductTypeResponse result = service.update(id,
                new UpdateFormulationProductTypeRequest(Optional.empty(), Optional.of("MSC"), Optional.empty()));

        assertThat(result.galenicCode()).isEqualTo("MSC");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when not found")
    void findById_notFound() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(ResourceNotFoundException.class);
    }
}
