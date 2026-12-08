package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaAuditEventType;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaAuditEventTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaAuditEventTypeRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaAuditEventRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaAuditEventTypeRepository;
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
@DisplayName("FormulaAuditEventTypeService Unit Tests")
class FormulaAuditEventTypeServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Mock
    private FormulaAuditEventTypeRepository repository;

    @Mock
    private FormulaAuditEventRepository auditEventRepository;

    @InjectMocks
    private FormulaAuditEventTypeService service;

    private UUID typeId;
    private FormulaAuditEventType eventType;

    @BeforeEach
    void setUp() {
        typeId = UUID.randomUUID();
        eventType = FormulaAuditEventType.builder().id(typeId).code("STATUS_CHANGED").label("Status changed")
                .active(true).build();
    }

    @Test
    @DisplayName("create stores a new active event type")
    void create_returnsActiveType_when_codeIsFree() {
        CreateFormulaAuditEventTypeRequest request =
                new CreateFormulaAuditEventTypeRequest("REVIEWED", "Formula reviewed");
        when(repository.existsByCode("REVIEWED")).thenReturn(false);
        when(repository.save(any(FormulaAuditEventType.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FormulaAuditEventTypeResponse response = service.create(request);

        assertThat(response.code()).isEqualTo("REVIEWED");
        assertThat(response.active()).isTrue();
    }

    @Test
    @DisplayName("create rejects a duplicate event type code")
    void create_throwsDuplicate_when_codeAlreadyExists() {
        CreateFormulaAuditEventTypeRequest request =
                new CreateFormulaAuditEventTypeRequest("STATUS_CHANGED", "Status changed");
        when(repository.existsByCode("STATUS_CHANGED")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class)
                .hasMessage("exception.formula.audit.event.type.code.already.exists");
        verify(repository, never()).save(any(FormulaAuditEventType.class));
    }

    @Test
    @DisplayName("delete refuses an event type referenced by existing history entries")
    void delete_throwsResourceInUse_when_referencedByHistory() {
        when(repository.findById(typeId)).thenReturn(Optional.of(eventType));
        when(auditEventRepository.countByEventType_Id(typeId)).thenReturn(7L);

        assertThatThrownBy(() -> service.delete(typeId)).isInstanceOf(ResourceInUseException.class)
                .hasMessage("exception.formula.audit.event.type.in.use");
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete removes an event type no history entry references")
    void delete_removesType_when_unreferenced() {
        when(repository.findById(typeId)).thenReturn(Optional.of(eventType));
        when(auditEventRepository.countByEventType_Id(typeId)).thenReturn(0L);

        service.delete(typeId);

        verify(repository).deleteById(typeId);
    }

    @Test
    @DisplayName("update applies the label and keeps the code when only the label is supplied")
    void update_appliesLabel_when_onlyLabelSupplied() {
        when(repository.findById(typeId)).thenReturn(Optional.of(eventType));
        when(repository.save(any(FormulaAuditEventType.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UpdateFormulaAuditEventTypeRequest request =
                new UpdateFormulaAuditEventTypeRequest(Optional.empty(), Optional.of("Workflow status changed"),
                        Optional.empty());

        FormulaAuditEventTypeResponse response = service.update(typeId, request);

        assertThat(response.label()).isEqualTo("Workflow status changed");
        assertThat(response.code()).isEqualTo("STATUS_CHANGED");
    }

    @Test
    @DisplayName("findById reports a missing event type as not found")
    void findById_throwsNotFound_when_typeMissing() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("exception.formula.audit.event.type.not.found.by.id");
    }
}
