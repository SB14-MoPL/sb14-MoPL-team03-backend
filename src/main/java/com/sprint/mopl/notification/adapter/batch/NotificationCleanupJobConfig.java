package com.sprint.mopl.notification.adapter.batch;

import com.sprint.mopl.global.metric.BatchMetricsListener;
import com.sprint.mopl.notification.adapter.infra.NotificationCleanupRepository;
import java.time.Clock;
import java.time.Duration;
import java.util.function.IntSupplier;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/** 읽은 지 24시간이 지난 알림과 7일이 지난 중복 방지 기록을 지운다. */
@Configuration
@RequiredArgsConstructor
public class NotificationCleanupJobConfig {

    private static final Duration READ_NOTIFICATION_RETENTION = Duration.ofHours(24);
    private static final Duration EVENT_RETENTION = Duration.ofDays(7);
    private static final int DELETE_SIZE = 100;

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final BatchMetricsListener batchMetricsListener;
    private final NotificationCleanupRepository notificationCleanupRepository;
    private final Clock clock;

    @Bean
    public Job notificationCleanupJob() {
        return new JobBuilder("notificationCleanupJob", jobRepository)
                .listener(batchMetricsListener)
                .start(deleteReadNotificationsStep())
                .next(deleteOldEventsStep())
                .build();
    }

    private Step deleteReadNotificationsStep() {
        return deleteStep(
                "deleteReadNotificationsStep",
                () -> notificationCleanupRepository.deleteNotificationsReadUntil(
                        clock.instant().minus(READ_NOTIFICATION_RETENTION), DELETE_SIZE));
    }

    private Step deleteOldEventsStep() {
        return deleteStep(
                "deleteOldEventsStep",
                () -> notificationCleanupRepository.deleteEventsProcessedUntil(
                        clock.instant().minus(EVENT_RETENTION), DELETE_SIZE));
    }

    /** 지울 것이 없을 때까지 {@code DELETE_SIZE}개씩 지운다. 한 번 지울 때마다 커밋한다. */
    private Step deleteStep(String name, IntSupplier deleteOnce) {
        Tasklet tasklet = (contribution, chunkContext) -> {
            int deletedCount = deleteOnce.getAsInt();
            contribution.incrementWriteCount(deletedCount);
            return RepeatStatus.continueIf(deletedCount > 0);
        };
        return new StepBuilder(name, jobRepository)
                .tasklet(tasklet, transactionManager)
                .listener(batchMetricsListener)
                .build();
    }
}
