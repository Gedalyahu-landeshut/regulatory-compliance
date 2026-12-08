package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.job.BatchExpiryJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Scheduler configuration for the raw material batch expiry job (MP-604 §8.1).
 *
 * <p>
 * Configures the Quartz scheduler to run {@link BatchExpiryJob} at a configurable cron schedule, following the same
 * shape as {@link JobScheduler}. The cron expression can be set via the {@code app.jobs.batch-expiry-cron} environment
 * variable.
 *
 * <p>
 * Default: {@code 0 30 2 * * ?} (every day at 2:30 AM — offset from the document-status job's 2:00 AM so the two daily
 * jobs do not contend for the same window).
 *
 * @since 1.0
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class BatchExpiryJobScheduler {

    @Value("${app.jobs.batch-expiry-cron:0 30 2 * * ?}")
    private String cronExpression;

    /**
     * Defines the Quartz Job for raw material batch expiry.
     *
     * @return the JobDetail for the batch expiry job
     */
    @Bean
    public JobDetail batchExpiryJobDetail() {
        return JobBuilder.newJob(BatchExpiryJob.class).withIdentity("batchExpiryJob", "rawmaterialBatchJobs")
                .withDescription("Expire raw material batches whose expiration date has passed").storeDurably()
                .requestRecovery().build();
    }

    /**
     * Defines the Quartz Trigger for the raw material batch expiry job.
     *
     * @return the Trigger for scheduling the job
     */
    @Bean
    public Trigger batchExpiryJobTrigger() {
        log.info("Scheduling raw material batch expiry job with cron: {}", cronExpression);

        return TriggerBuilder.newTrigger().forJob(batchExpiryJobDetail())
                .withIdentity("batchExpiryTrigger", "rawmaterialBatchJobs")
                .withDescription("Trigger for raw material batch expiry job")
                .withSchedule(
                        CronScheduleBuilder.cronSchedule(cronExpression).withMisfireHandlingInstructionFireAndProceed())
                .build();
    }
}
