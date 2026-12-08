package com.genericsoftware.regplatform.core.job;

import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialDocumentService;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialDocumentService.DocumentStatusRecalculationSummary;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

/**
 * Quartz Job for recalculating raw material document statuses based on expiration dates.
 *
 * <p>
 * This scheduled job runs periodically (configured via cron expression) to recalculate and update the status of all raw
 * material documents. The job delegates all batch processing and status update logic to
 * {@link RawMaterialDocumentService#recalculateAllDocumentStatuses(int)}.
 * </p>
 *
 * <p>
 * The job is configured for clustering (multiple application instances) and includes comprehensive logging.
 * </p>
 *
 * @since 1.0
 */
@Component
@Slf4j
public class RawMaterialDocumentStatusRecalculationJob implements Job {

    private static final int BATCH_SIZE = 100;

    private final RawMaterialDocumentService rawMaterialDocumentService;

    public RawMaterialDocumentStatusRecalculationJob(RawMaterialDocumentService rawMaterialDocumentService) {
        this.rawMaterialDocumentService = rawMaterialDocumentService;
    }

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting raw material document status recalculation job");

        long startTime = System.currentTimeMillis();

        DocumentStatusRecalculationSummary summary =
                rawMaterialDocumentService.recalculateAllDocumentStatuses(BATCH_SIZE);

        long duration = System.currentTimeMillis() - startTime;
        log.info("Raw material document status recalculation completed. Total: {}, Changes: {}, Duration: {}ms",
                summary.totalProcessed(), summary.statusChanges(), duration);
    }
}
