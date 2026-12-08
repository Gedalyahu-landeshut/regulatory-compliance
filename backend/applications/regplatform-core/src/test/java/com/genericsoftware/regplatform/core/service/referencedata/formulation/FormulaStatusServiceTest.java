package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.FormulaStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateFormulaStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FormulaStatusService Unit Tests")
class FormulaStatusServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Mock
    private FormulaStatusRepository repository;

    @Mock
    private FormulaRepository formulaRepository;

    @InjectMocks
    private FormulaStatusService service;

    private UUID statusId;
    private FormulaStatus standardStatus;
    private FormulaStatus customStatus;

    @BeforeEach
    void setUp() {
        statusId = UUID.randomUUID();
        standardStatus = FormulaStatus.builder().id(statusId).code("VALIDATED").label("Validated").color("#A7F3D0")
                .locksComposition(true).displayOrder(50).standard(true).active(true).build();
        customStatus = FormulaStatus.builder().id(statusId).code("PILOT").label("Pilot run").color("#DBEAFE")
                .locksComposition(false).displayOrder(80).standard(false).active(true).build();
    }

    private static UpdateFormulaStatusRequest lockChange(boolean locksComposition) {
        return new UpdateFormulaStatusRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(locksComposition), Optional.empty(), Optional.empty());
    }

    @Test
    @DisplayName("create fixes the standard flag to false so an admin cannot forge a standard status")
    void create_marksStatusAsCustom_when_created() {
        CreateFormulaStatusRequest request = new CreateFormulaStatusRequest("PILOT", "Pilot run", "#DBEAFE", false, 80);
        when(repository.existsByCode("PILOT")).thenReturn(false);
        when(repository.save(any(FormulaStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FormulaStatusResponse response = service.create(request);

        assertThat(response.standard()).isFalse();
        assertThat(response.locksComposition()).isFalse();
        assertThat(response.active()).isTrue();
    }

    @Test
    @DisplayName("create rejects a duplicate status code")
    void create_throwsDuplicate_when_codeAlreadyExists() {
        CreateFormulaStatusRequest request =
                new CreateFormulaStatusRequest("VALIDATED", "Validated", "#A7F3D0", true, 50);
        when(repository.existsByCode("VALIDATED")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class)
                .hasMessage("exception.formula.status.code.already.exists");
        verify(repository, never()).save(any(FormulaStatus.class));
    }

    @Test
    @DisplayName("update refuses to change the composition lock of a standard status")
    void update_throwsBusinessRule_when_standardStatusLockChanged() {
        when(repository.findById(statusId)).thenReturn(Optional.of(standardStatus));

        assertThatThrownBy(() -> service.update(statusId, lockChange(false)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("exception.formula.status.standard.lock.immutable");

        assertThat(standardStatus.getLocksComposition()).isTrue();
        verify(repository, never()).save(any(FormulaStatus.class));
    }

    @Test
    @DisplayName("update accepts a standard status resubmitting its unchanged lock behaviour")
    void update_succeeds_when_standardStatusResubmitsSameLock() {
        when(repository.findById(statusId)).thenReturn(Optional.of(standardStatus));
        when(repository.save(any(FormulaStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FormulaStatusResponse response = service.update(statusId, lockChange(true));

        assertThat(response.locksComposition()).isTrue();
    }

    @Test
    @DisplayName("update allows relabelling a standard status, which §4.1 does not protect")
    void update_appliesLabelChange_when_standardStatusRelabelled() {
        when(repository.findById(statusId)).thenReturn(Optional.of(standardStatus));
        when(repository.save(any(FormulaStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UpdateFormulaStatusRequest request = new UpdateFormulaStatusRequest(Optional.empty(),
                Optional.of("Approved"), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        FormulaStatusResponse response = service.update(statusId, request);

        assertThat(response.label()).isEqualTo("Approved");
    }

    @Test
    @DisplayName("update allows a custom status to redefine its own composition lock")
    void update_appliesLockChange_when_statusIsCustom() {
        when(repository.findById(statusId)).thenReturn(Optional.of(customStatus));
        when(repository.save(any(FormulaStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FormulaStatusResponse response = service.update(statusId, lockChange(true));

        assertThat(response.locksComposition()).isTrue();
    }

    @Test
    @DisplayName("delete refuses a standard status")
    void delete_throwsBusinessRule_when_statusIsStandard() {
        when(repository.findById(statusId)).thenReturn(Optional.of(standardStatus));

        assertThatThrownBy(() -> service.delete(statusId)).isInstanceOf(BusinessRuleException.class)
                .hasMessage("exception.formula.status.standard.immutable");
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete refuses a custom status still held by a formula")
    void delete_throwsResourceInUse_when_statusHeldByFormula() {
        when(repository.findById(statusId)).thenReturn(Optional.of(customStatus));
        when(formulaRepository.countByStatus_Id(statusId)).thenReturn(3L);

        assertThatThrownBy(() -> service.delete(statusId)).isInstanceOf(ResourceInUseException.class)
                .hasMessage("exception.formula.status.in.use");
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete removes an unused custom status")
    void delete_removesStatus_when_customAndUnused() {
        when(repository.findById(statusId)).thenReturn(Optional.of(customStatus));
        when(formulaRepository.countByStatus_Id(statusId)).thenReturn(0L);

        service.delete(statusId);

        verify(repository).deleteById(statusId);
    }

    @Test
    @DisplayName("findById reports a missing status as not found")
    void findById_throwsNotFound_when_statusMissing() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("exception.formula.status.not.found.by.id");
    }

    @Test
    @DisplayName("findAllActive returns the active statuses in workflow order")
    void findAllActive_returnsOrderedStatuses_when_called() {
        when(repository.findAllByActiveTrueOrderByDisplayOrderAsc()).thenReturn(List.of(customStatus,
                standardStatus));

        List<FormulaStatusResponse> result = service.findAllActive();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).code()).isEqualTo("PILOT");
    }
}
