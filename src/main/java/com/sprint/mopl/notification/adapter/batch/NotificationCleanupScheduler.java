package com.sprint.mopl.notification.adapter.batch;

import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationCleanupScheduler {

    private final JobOperator jobOperator;
    private final Job notificationCleanupJob;
    private final Clock clock;

    /** 매시 정각에 정리한다. 실행 시각을 넣어 매번 새 실행으로 구분한다. */
    @Scheduled(cron = "0 0 * * * *")
    public void cleanUp() throws JobExecutionException {
        JobParameters parameters =
                new JobParametersBuilder().addLong("runAt", clock.millis()).toJobParameters();
        jobOperator.start(notificationCleanupJob, parameters);
    }
}
