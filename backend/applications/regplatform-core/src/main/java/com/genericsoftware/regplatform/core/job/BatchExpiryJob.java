package com.genericsoftware.regplatform.core.job;

import com.genericsoftware.regplatform.core.service.rawmaterial.RawmaterialBatchService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

/**
 * Quartz Job that expires overdue raw material batches (MP-604 §8.1).
 *
 * <p>
 * Runs daily (configured via cron expression, see
 * {@link com.genericsoftware.regplatform.core.config.BatchExpiryJobScheduler}) and delegates all matching/transition/audit
 * logic to {@link RawmaterialBatchService#expireOverdueBatches()}, which runs with no authenticated user — the audit
 * entries it writes carry a {@code null} {@code userId}, distinguishing this job's transitions from a manual status
 * change.
 *
 * <p>
 * Follows the same shape as {@link RawMaterialDocumentStatusRecalculationJob}, the codebase's only other Quartz job at
 * the time this class was added.
 *
 * @see RawMaterialDocumentStatusRecalculationJob
 * @since 1.0
 */
@Component
@Slf4j
public class BatchExpiryJob implements Job {

    private final RawmaterialBatchService batchService;

    public BatchExpiryJob(RawmaterialBatchService batchService) {
        this.batchService = batchService;
    }

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting raw material batch expiry job");

        long startTime = System.currentTimeMillis();
        batchService.expireOverdueBatches();
        long duration = System.currentTimeMillis() - startTime;

        log.info("Raw material batch expiry job completed. Duration: {}ms", duration);
    }
}
