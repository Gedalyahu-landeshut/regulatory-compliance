package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchStatusRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.BatchStatusRepository;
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
@DisplayName("BatchStatusService Unit Tests")
class BatchStatusServiceTest {

    @Mock
    private BatchStatusRepository repository;

    @Mock
    private RawmaterialBatchRepository batchRepository;

    @InjectMocks
    private BatchStatusService service;

    private UUID standardId;
    private BatchStatus standardStatus;
    private UUID customId;
    private BatchStatus customStatus;

    @BeforeEach
    void setUp() {
        standardId = UUID.randomUUID();
        standardStatus = BatchStatus.builder().id(standardId).code("RELEASED").label("Released").color("#BBF7D0")
                .standard(true).system(false).active(true).build();

        customId = UUID.randomUUID();
        customStatus = BatchStatus.builder().id(customId).code("ON_HOLD").label("On Hold").color("#FFEDD5")
                .standard(false).system(false).active(true).build();
    }

    @Test
    @DisplayName("create rejects duplicate code")
    void create_rejectsDuplicateCode_when_codeAlreadyExists() {
        when(repository.existsByCode("ON_HOLD")).thenReturn(true);

        assertThatThrownBy(
                () -> service.create(new CreateBatchStatusRequest("ON_HOLD", "On Hold", "#FFEDD5")))
                        .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create always creates a non-standard, non-system status")
    void create_createsCustomStatus_when_requestValid() {
        when(repository.existsByCode("ON_HOLD")).thenReturn(false);
        when(repository.save(any(BatchStatus.class))).thenReturn(customStatus);

        var response = service.create(new CreateBatchStatusRequest("ON_HOLD", "On Hold", "#FFEDD5"));

        assertThat(response.standard()).isFalse();
        assertThat(response.system()).isFalse();
    }

    @Test
    @DisplayName("update rejects a standard status")
    void update_rejectsStandardStatus_when_targetIsStandard() {
        when(repository.findById(standardId)).thenReturn(Optional.of(standardStatus));

        assertThatThrownBy(() -> service.update(standardId,
                new UpdateBatchStatusRequest(Optional.empty(), Optional.of("Renamed"), Optional.empty(),
                        Optional.empty()))).isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects a system status the same way as any other standard status")
    void update_rejectsSystemStatus_when_targetIsSystemManaged() {
        BatchStatus expired = BatchStatus.builder().id(standardId).code("EXPIRED").label("Expired").color("#E2E8F0")
                .standard(true).system(true).active(true).build();
        when(repository.findById(standardId)).thenReturn(Optional.of(expired));

        assertThatThrownBy(
                () -> service.update(standardId, new UpdateBatchStatusRequest(Optional.of("SHOULD_NOT_APPLY"),
                        Optional.empty(), Optional.empty(), Optional.empty())))
                .isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update rejects duplicate code on a custom status")
    void update_rejectsDuplicateCode_when_newCodeAlreadyExists() {
        when(repository.findById(customId)).thenReturn(Optional.of(customStatus));
        when(repository.existsByCodeAndIdNot("RELEASED", customId)).thenReturn(true);

        assertThatThrownBy(() -> service.update(customId,
                new UpdateBatchStatusRequest(Optional.of("RELEASED"), Optional.empty(), Optional.empty(),
                        Optional.empty()))).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update applies changes to a custom status")
    void update_appliesChanges_when_targetIsCustom() {
        when(repository.findById(customId)).thenReturn(Optional.of(customStatus));
        when(repository.existsByCodeAndIdNot("ON_HOLD_2", customId)).thenReturn(false);
        when(repository.save(any(BatchStatus.class))).thenReturn(customStatus);

        service.update(customId, new UpdateBatchStatusRequest(Optional.of("ON_HOLD_2"), Optional.empty(),
                Optional.empty(), Optional.empty()));

        verify(repository).save(customStatus);
        assertThat(customStatus.getCode()).isEqualTo("ON_HOLD_2");
    }

    @Test
    @DisplayName("delete rejects a standard status")
    void delete_rejectsStandardStatus_when_targetIsStandard() {
        when(repository.findById(standardId)).thenReturn(Optional.of(standardStatus));

        assertThatThrownBy(() -> service.delete(standardId)).isInstanceOf(BusinessRuleException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete rejects a custom status currently in use")
    void delete_rejectsInUseStatus_when_batchesReferenceIt() {
        when(repository.findById(customId)).thenReturn(Optional.of(customStatus));
        when(batchRepository.countByBatchStatusId(customId)).thenReturn(2L);

        assertThatThrownBy(() -> service.delete(customId)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete removes an unused custom status")
    void delete_removesStatus_when_customAndUnused() {
        when(repository.findById(customId)).thenReturn(Optional.of(customStatus));
        when(batchRepository.countByBatchStatusId(customId)).thenReturn(0L);

        service.delete(customId);

        verify(repository).deleteById(customId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when not found")
    void getById_throwsResourceNotFoundException_when_statusMissing() {
        when(repository.findById(customId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(customId)).isInstanceOf(ResourceNotFoundException.class);
    }
}
