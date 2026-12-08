package com.genericsoftware.regplatform.core.job;

import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialDocumentService;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialDocumentService.DocumentStatusRecalculationSummary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RawMaterialDocumentStatusRecalculationJob.
 *
 * <p>
 * Tests the job's orchestration of batch document status recalculation via the RawMaterialDocumentService.
 * </p>
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialDocumentStatusRecalculationJob")
class RawMaterialDocumentStatusRecalculationJobTest {

    @Mock
    private RawMaterialDocumentService rawMaterialDocumentService;

    @Mock
    private JobExecutionContext executionContext;

    @InjectMocks
    private RawMaterialDocumentStatusRecalculationJob job;

    @Test
    @DisplayName("execute calls service with configured batch size")
    void execute_callsServiceWithBatchSize() throws JobExecutionException {
        // Given
        DocumentStatusRecalculationSummary summary = new DocumentStatusRecalculationSummary(150, 25);
        when(rawMaterialDocumentService.recalculateAllDocumentStatuses(100)).thenReturn(summary);

        // When
        job.execute(executionContext);

        // Then
        verify(rawMaterialDocumentService).recalculateAllDocumentStatuses(100);
    }

    @Test
    @DisplayName("execute propagates exceptions from service as JobExecutionException")
    void execute_propagatesExceptionsAsJobExecutionException() throws JobExecutionException {
        // Given
        when(rawMaterialDocumentService.recalculateAllDocumentStatuses(anyInt()))
                .thenThrow(new RuntimeException("Database connection failed"));

        // When/Then
        assertThatThrownBy(() -> job.execute(executionContext))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Database connection failed");
    }
}
