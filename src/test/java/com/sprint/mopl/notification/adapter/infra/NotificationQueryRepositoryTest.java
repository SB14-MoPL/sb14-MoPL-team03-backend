package com.sprint.mopl.notification.adapter.infra;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.notification.application.dto.NotificationCursor;
import com.sprint.mopl.notification.application.dto.NotificationView;
import com.sprint.mopl.notification.domain.Notification;
import com.sprint.mopl.notification.domain.NotificationKind;
import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.support.IntegrationTest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class NotificationQueryRepositoryTest {

    private static final Instant BASE = Instant.parse("2026-12-28T00:00:00.123456Z");

    @Autowired
    NotificationQueryRepository notificationQueryRepository;

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @ParameterizedTest
    @EnumSource(SortDirection.class)
    @DisplayName("수정 시각이 같은 알림이 있어도 빠지거나 겹치지 않게 이어 조회하고 남의 알림은 제외한다")
    void findPageContinuesWithoutGapOrDuplicate(SortDirection direction) {
        UUID receiverId = UUID.randomUUID();
        // 먼저 저장한 알림의 ID가 더 작다.
        List<UUID> expected = new ArrayList<>(List.of(
                save(receiverId, BASE.minusSeconds(1)),
                save(receiverId, BASE),
                save(receiverId, BASE),
                save(receiverId, BASE),
                save(receiverId, BASE.plusSeconds(1))));
        save(UUID.randomUUID(), BASE);
        if (direction == SortDirection.DESCENDING) {
            expected = expected.reversed();
        }

        List<UUID> found = new ArrayList<>();
        List<NotificationView> page =
                notificationQueryRepository.findPage(receiverId, NotificationCursor.FIRST, 2, direction);
        while (!page.isEmpty()) {
            page.forEach(view -> found.add(view.id()));
            NotificationView last = page.getLast();
            page = notificationQueryRepository.findPage(
                    receiverId, new NotificationCursor(last.updatedAt(), last.id()), 2, direction);
        }

        assertThat(found).containsExactlyElementsOf(expected);
        assertThat(notificationQueryRepository.countByReceiverId(receiverId)).isEqualTo(5);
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
}
