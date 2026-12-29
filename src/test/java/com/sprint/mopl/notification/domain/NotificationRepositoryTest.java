package com.sprint.mopl.notification.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class NotificationRepositoryTest {

    private static final Instant BASE = Instant.parse("2026-12-28T00:00:00.123456Z");

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private final UUID receiverId = UUID.randomUUID();

    @Test
    @DisplayName("기준 알림까지만 읽음으로 바꾸고 이후 알림과 남의 알림은 그대로 둔다")
    void markReadThroughBoundary() {
        UUID older = save(receiverId, BASE.minusSeconds(1));
        UUID boundary = save(receiverId, BASE);
        UUID sameTimeLaterId = save(receiverId, BASE);
        UUID newer = save(receiverId, BASE.plusSeconds(1));
        UUID others = save(UUID.randomUUID(), BASE.minusSeconds(1));

        int updated = notificationRepository.markReadThrough(receiverId, BASE, boundary, BASE.plusSeconds(10));

        assertThat(updated).isEqualTo(2);
        assertThat(find(older).isRead()).isTrue();
        assertThat(find(boundary).isRead()).isTrue();
        assertThat(find(sameTimeLaterId).isRead()).isFalse();
        assertThat(find(newer).isRead()).isFalse();
        assertThat(find(others).isRead()).isFalse();
        assertThat(notificationRepository.countByReceiverIdAndReadAtIsNull(receiverId))
                .isEqualTo(2);
    }

    @Test
    @DisplayName("다시 읽음 처리해도 처음 읽은 시각과 수정 시각은 바뀌지 않는다")
    void markReadThroughKeepsFirstReadAt() {
        UUID id = save(receiverId, BASE);
        Instant firstReadAt = BASE.plusSeconds(10);
        notificationRepository.markReadThrough(receiverId, BASE, id, firstReadAt);

        int updated = notificationRepository.markReadThrough(receiverId, BASE, id, firstReadAt.plusSeconds(3600));

        assertThat(updated).isZero();
        assertThat(find(id).getReadAt()).isEqualTo(firstReadAt);
        assertThat(find(id).getUpdatedAt()).isEqualTo(BASE);
    }

    /** 수정 시각은 자동으로 채워지므로 저장한 뒤 원하는 값(DB는 UTC)으로 바꾼다. */
    private UUID save(UUID receiverId, Instant updatedAt) {
        UUID id = notificationRepository
                .saveAndFlush(Notification.create(
                        receiverId, UUID.randomUUID(), NotificationKind.FOLLOW, "새 팔로우", "우디님이 팔로우했습니다.", null))
                .getId();
        jdbcTemplate.update(
                "update notifications set updated_at = ? where id = uuid_to_bin(?)",
                LocalDateTime.ofInstant(updatedAt, ZoneOffset.UTC),
                id.toString());
        return id;
    }

    private Notification find(UUID id) {
        return notificationRepository.findById(id).orElseThrow();
    }
}
