package com.sprint.mopl.notification.adapter.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.notification.domain.Notification;
import com.sprint.mopl.notification.domain.NotificationKind;
import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.support.IntegrationTest;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

/** 배치는 스스로 커밋하므로 테스트 트랜잭션을 쓰지 않고, 만든 데이터를 직접 지운다. */
@IntegrationTest
class NotificationCleanupJobTest {

    @Autowired
    NotificationCleanupScheduler notificationCleanupScheduler;

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    JdbcClient jdbcClient;

    private final UUID receiverId = UUID.randomUUID();

    @AfterEach
    void deleteTestData() {
        jdbcClient
                .sql("delete from notifications where receiver_id = uuid_to_bin(?)")
                .param(receiverId.toString())
                .update();
        jdbcClient
                .sql("delete from notification_events where receiver_id = uuid_to_bin(?)")
                .param(receiverId.toString())
                .update();
    }

    @Test
    @DisplayName("보관 기간이 지난 알림과 기록만 지우고, 다시 실행해도 결과가 같다")
    void deletesOnlyExpired() throws Exception {
        UUID readLongAgo = saveNotification(Duration.ofHours(24).plusMinutes(1));
        UUID readRecently = saveNotification(Duration.ofHours(24).minusMinutes(1));
        UUID unread = saveNotification(null);
        saveEvent(Duration.ofDays(7).plusMinutes(1));
        saveEvent(Duration.ofDays(7).minusMinutes(1));

        notificationCleanupScheduler.cleanUp();
        assertOnlyExpiredDeleted(readLongAgo, readRecently, unread);

        notificationCleanupScheduler.cleanUp();
        assertOnlyExpiredDeleted(readLongAgo, readRecently, unread);
    }

    private void assertOnlyExpiredDeleted(UUID readLongAgo, UUID readRecently, UUID unread) {
        assertThat(notificationRepository.existsById(readLongAgo)).isFalse();
        assertThat(notificationRepository.existsById(readRecently)).isTrue();
        assertThat(notificationRepository.existsById(unread)).isTrue();
        assertThat(countEvents()).isEqualTo(1);
    }

    /** @param readAgo 읽은 뒤 지난 시간. null이면 안 읽은 알림이다. */
    private UUID saveNotification(Duration readAgo) {
        UUID id = notificationRepository
                .save(Notification.create(
                        receiverId, UUID.randomUUID(), NotificationKind.FOLLOW, "새 팔로우", "우디님이 팔로우했습니다.", null))
                .getId();
        // 안 읽은 알림은 오래됐어도 지우지 않는지 보려고 모두 30일 전에 만든 것으로 바꾼다.
        jdbcClient
                .sql("update notifications set created_at = ?, updated_at = ?, read_at = ? where id = uuid_to_bin(?)")
                .params(
                        utcAgo(Duration.ofDays(30)),
                        utcAgo(Duration.ofDays(30)),
                        readAgo == null ? null : utcAgo(readAgo),
                        id.toString())
                .update();
        return id;
    }

    private void saveEvent(Duration processedAgo) {
        jdbcClient
                .sql("insert into notification_events values (uuid_to_bin(?), uuid_to_bin(?), ?)")
                .params(receiverId.toString(), UUID.randomUUID().toString(), utcAgo(processedAgo))
                .update();
    }

    private long countEvents() {
        return jdbcClient
                .sql("select count(*) from notification_events where receiver_id = uuid_to_bin(?)")
                .param(receiverId.toString())
                .query(Long.class)
                .single();
    }

    private LocalDateTime utcAgo(Duration ago) {
        return LocalDateTime.ofInstant(Instant.now().minus(ago), ZoneOffset.UTC);
    }
}
