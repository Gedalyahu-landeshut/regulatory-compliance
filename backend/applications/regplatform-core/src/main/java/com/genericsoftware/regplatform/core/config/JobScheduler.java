package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.job.RawMaterialDocumentStatusRecalculationJob;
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
 * Scheduler configuration for raw material document status recalculation job.
 *
 * <p>
 * Configures the Quartz scheduler to run the RawMaterialDocumentStatusRecalculationJob at a configurable cron schedule.
 * The cron expression can be set via the <code>app.jobs.document-status-cron</code> environment variable.
 * </p>
 *
 * <p>
 * Default: 0 0 2 * * ? (Every day at 2:00 AM)
 * </p>
 *
 * @since 1.0
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class JobScheduler {

    @Value("${app.jobs.document-status-cron:0 0 2 * * ?}")
    private String cronExpression;

    /**
     * Defines the Quartz Job for raw material document status recalculation.
     *
     * <p>
     * Configuration:
     * <ul>
     * <li>Job class: RawMaterialDocumentStatusRecalculationJob</li>
     * <li>Identity: rawMaterialDocumentStatusJob</li>
     * <li>Durable: true (survives restart without trigger)</li>
     * <li>Requests recovery: true (re-run if interrupted)</li>
     * </ul>
     *
     * @return the JobDetail for raw material document status recalculation
     */
    @Bean
    public JobDetail rawMaterialDocumentStatusJobDetail() {
        return JobBuilder.newJob(RawMaterialDocumentStatusRecalculationJob.class)
                .withIdentity("rawMaterialDocumentStatusJob", "documentJobs")
                .withDescription("Recalculate raw material document statuses based on expiration dates").storeDurably()
                .requestRecovery().build();
    }

    /**
     * Defines the Quartz Trigger for raw material document status recalculation job.
     *
     * <p>
     * Configuration:
     * <ul>
     * <li>Trigger type: Cron</li>
     * <li>Cron expression: configurable via app.jobs.document-status-cron</li>
     * <li>Identity: rawMaterialDocumentStatusTrigger</li>
     * <li>Misfire behavior: Fire now if job was missed</li>
     * </ul>
     *
     * @return the Trigger for scheduling the job
     */
    @Bean
    public Trigger rawMaterialDocumentStatusJobTrigger() {
        log.info("Scheduling raw material document status recalculation job with cron: {}", cronExpression);

        return TriggerBuilder.newTrigger().forJob(rawMaterialDocumentStatusJobDetail())
                .withIdentity("rawMaterialDocumentStatusTrigger", "documentJobs")
                .withDescription("Trigger for raw material document status recalculation job")
                .withSchedule(
                        CronScheduleBuilder.cronSchedule(cronExpression).withMisfireHandlingInstructionFireAndProceed())
                .build();
    }
}
