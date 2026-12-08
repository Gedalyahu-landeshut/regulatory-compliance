package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.AnalysisDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateAnalysisDefinitionRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecificationRowRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRowRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.AnalysisDefinitionRepository;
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
@DisplayName("AnalysisDefinitionService Unit Tests")
class AnalysisDefinitionServiceTest {

    @Mock
    private AnalysisDefinitionRepository repository;

    @Mock
    private RawMaterialSpecificationRowRepository specificationRowRepository;

    @Mock
    private RawmaterialBatchAnalysisRowRepository batchAnalysisRowRepository;

    @InjectMocks
    private AnalysisDefinitionService service;

    private UUID id;
    private AnalysisDefinition entity;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = AnalysisDefinition.builder().id(id).name("pH").resultType(AnalysisResultType.NUMERIC).hasUnit(false)
                .active(true).build();
    }

    @Test
    @DisplayName("create returns response when name is unique")
    void create_returnsResponse_whenNameIsUnique() {
        when(repository.existsByName("pH")).thenReturn(false);
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response = service
                .create(new CreateAnalysisDefinitionRequest("pH", AnalysisResultType.NUMERIC, Optional.empty(),
                        Optional.empty()));

        assertThat(response.name()).isEqualTo("pH");
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_throwsDuplicateResourceException_whenNameAlreadyExists() {
        when(repository.existsByName("pH")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateAnalysisDefinitionRequest("pH", AnalysisResultType.NUMERIC,
                Optional.empty(), Optional.empty()))).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create allows hasUnit=true when resultType is NUMERIC")
    void create_returnsResponse_whenHasUnitTrueAndResultTypeNumeric() {
        when(repository.existsByName("pH")).thenReturn(false);
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response = service.create(new CreateAnalysisDefinitionRequest("pH",
                AnalysisResultType.NUMERIC, Optional.of(true), Optional.empty()));

        assertThat(response).isNotNull();
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("create rejects hasUnit=true when resultType is TEXT_FREE")
    void create_throwsBusinessRuleException_whenHasUnitTrueAndResultTypeTextFree() {
        when(repository.existsByName("Odor")).thenReturn(false);

        assertThatThrownBy(() -> service.create(new CreateAnalysisDefinitionRequest("Odor",
                AnalysisResultType.TEXT_FREE, Optional.of(true), Optional.empty())))
                        .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create rejects hasUnit=true when resultType is TEXT_CONTROLLED")
    void create_throwsBusinessRuleException_whenHasUnitTrueAndResultTypeTextControlled() {
        when(repository.existsByName("Appearance")).thenReturn(false);

        assertThatThrownBy(() -> service.create(new CreateAnalysisDefinitionRequest("Appearance",
                AnalysisResultType.TEXT_CONTROLLED, Optional.of(true), Optional.empty())))
                        .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create allows hasUnit=false regardless of resultType")
    void create_returnsResponse_whenHasUnitFalseAndResultTypeTextFree() {
        when(repository.existsByName("Odor")).thenReturn(false);
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response = service.create(new CreateAnalysisDefinitionRequest("Odor",
                AnalysisResultType.TEXT_FREE, Optional.of(false), Optional.empty()));

        assertThat(response).isNotNull();
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("update applies name change when definition is not referenced by any spec row")
    void update_appliesNameChange_whenNotReferencedBySpecRow() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameAndIdNot("pH Level", id)).thenReturn(false);
        when(specificationRowRepository.existsByAnalysisDefinitionId(id)).thenReturn(false);
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response =
                service.update(id, new UpdateAnalysisDefinitionRequest(Optional.of("pH Level"), Optional.empty(),
                        Optional.empty()));

        assertThat(response).isNotNull();
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("update rejects name change when definition is referenced by a spec row")
    void update_throwsBusinessRuleException_whenNameChangedAndReferencedBySpecRow() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(specificationRowRepository.existsByAnalysisDefinitionId(id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.of("pH Level"), Optional.empty(), Optional.empty())))
                        .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update allows a no-op name (same value) even when referenced by a spec row")
    void update_allowsSameName_whenReferencedBySpecRow() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByNameAndIdNot("pH", id)).thenReturn(false);
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response =
                service.update(id, new UpdateAnalysisDefinitionRequest(Optional.of("pH"), Optional.empty(),
                        Optional.empty()));

        assertThat(response).isNotNull();
        verify(specificationRowRepository, never()).existsByAnalysisDefinitionId(any());
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("update allows hasUnit/active changes even when referenced by a spec row")
    void update_appliesHasUnitAndActiveChanges_whenReferencedBySpecRow() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response = service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.empty(), Optional.of(true), Optional.of(false)));

        assertThat(response).isNotNull();
        verify(specificationRowRepository, never()).existsByAnalysisDefinitionId(any());
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("update allows hasUnit=true when the definition's resultType is NUMERIC")
    void update_appliesHasUnitTrue_whenResultTypeNumeric() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(entity);

        AnalysisDefinitionResponse response = service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.empty(), Optional.of(true), Optional.empty()));

        assertThat(response).isNotNull();
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("update rejects hasUnit=true when the definition's resultType is TEXT_FREE")
    void update_throwsBusinessRuleException_whenHasUnitTrueAndResultTypeTextFree() {
        AnalysisDefinition textFreeEntity = AnalysisDefinition.builder().id(id).name("Odor")
                .resultType(AnalysisResultType.TEXT_FREE).hasUnit(false).active(true).build();
        when(repository.findById(id)).thenReturn(Optional.of(textFreeEntity));

        assertThatThrownBy(() -> service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.empty(), Optional.of(true), Optional.empty())))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects hasUnit=true when the definition's resultType is TEXT_CONTROLLED")
    void update_throwsBusinessRuleException_whenHasUnitTrueAndResultTypeTextControlled() {
        AnalysisDefinition textControlledEntity = AnalysisDefinition.builder().id(id).name("Appearance")
                .resultType(AnalysisResultType.TEXT_CONTROLLED).hasUnit(false).active(true).build();
        when(repository.findById(id)).thenReturn(Optional.of(textControlledEntity));

        assertThatThrownBy(() -> service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.empty(), Optional.of(true), Optional.empty())))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update allows hasUnit=false regardless of resultType")
    void update_appliesHasUnitFalse_whenResultTypeTextFree() {
        AnalysisDefinition textFreeEntity = AnalysisDefinition.builder().id(id).name("Odor")
                .resultType(AnalysisResultType.TEXT_FREE).hasUnit(false).active(true).build();
        when(repository.findById(id)).thenReturn(Optional.of(textFreeEntity));
        when(repository.save(any(AnalysisDefinition.class))).thenReturn(textFreeEntity);

        AnalysisDefinitionResponse response = service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.empty(), Optional.of(false), Optional.empty()));

        assertThat(response).isNotNull();
        verify(repository).save(any(AnalysisDefinition.class));
    }

    @Test
    @DisplayName("update rejects an untouched hasUnit=true carried over when resultType is TEXT_FREE")
    void update_throwsBusinessRuleException_whenHasUnitOmittedButAlreadyTrueAndResultTypeTextFree() {
        AnalysisDefinition textFreeEntityWithUnit = AnalysisDefinition.builder().id(id).name("Odor")
                .resultType(AnalysisResultType.TEXT_FREE).hasUnit(true).active(true).build();
        when(repository.findById(id)).thenReturn(Optional.of(textFreeEntityWithUnit));

        assertThatThrownBy(() -> service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.empty(), Optional.empty(), Optional.of(false))))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_throwsDuplicateResourceException_whenNameAlreadyTaken() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(specificationRowRepository.existsByAnalysisDefinitionId(id)).thenReturn(false);
        when(repository.existsByNameAndIdNot("Viscosity", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.of("Viscosity"), Optional.empty(), Optional.empty())))
                        .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws when definition not found")
    void update_throwsResourceNotFoundException_whenMissing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id,
                new UpdateAnalysisDefinitionRequest(Optional.of("pH Level"), Optional.empty(), Optional.empty())))
                        .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getById returns response when present")
    void getById_returnsResponse_whenPresent() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        assertThat(service.getById(id).name()).isEqualTo("pH");
    }

    @Test
    @DisplayName("getById throws when missing")
    void getById_throwsResourceNotFoundException_whenMissing() {
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("delete removes definition when present")
    void delete_removesDefinition_whenPresent() {
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(batchAnalysisRowRepository.existsByAnalysisDefinitionId(id)).thenReturn(false);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    @DisplayName("delete throws when missing")
    void delete_throwsResourceNotFoundException_whenMissing() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete throws ResourceInUse when referenced by a recorded analysis row")
    void delete_throwsResourceInUse_when_referencedByAnAnalysisRow() {
        // Given - the fk_rm_batch_analysis_row_definition edge is ON DELETE RESTRICT (MP-689), so the delete must be
        // refused here rather than reaching the database and surfacing as an opaque 500.
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(batchAnalysisRowRepository.existsByAnalysisDefinitionId(id)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }
}
