package com.sprint.mopl.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.notification.domain.Notification;
import com.sprint.mopl.notification.domain.NotificationKind;
import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class NotificationCommandServiceTest {

    @Autowired
    NotificationCommandService notificationCommandService;

    @Autowired
    NotificationQueryService notificationQueryService;

    @Autowired
    NotificationRepository notificationRepository;

    private final UUID receiverId = UUID.randomUUID();

    @Test
    @DisplayName("알림함을 연 뒤에 온 알림은 안 읽음으로 남는다")
    void readAllKeepsNotificationArrivedAfterOpening() {
        UUID seen = save();
        String readThrough = openInbox();
        UUID arrivedLater = save();

        long unreadCount = notificationCommandService.readAll(receiverId, readThrough);

        assertThat(unreadCount).isEqualTo(1);
        assertThat(isRead(seen)).isTrue();
        assertThat(isRead(arrivedLater)).isFalse();
    }

    @Test
    @DisplayName("빈 알림함을 연 뒤에 온 알림도 안 읽음으로 남는다")
    void readAllAfterOpeningEmptyInbox() {
        String readThrough = openInbox();
        UUID arrivedLater = save();

        long unreadCount = notificationCommandService.readAll(receiverId, readThrough);

        assertThat(unreadCount).isEqualTo(1);
        assertThat(isRead(arrivedLater)).isFalse();
    }

    /** 알림함을 열고 화면이 받는 읽음 기준을 돌려준다. */
    private String openInbox() {
        CursorRequest firstPage = new CursorRequest(null, null, 20, SortDirection.DESCENDING);
        return notificationQueryService.getNotifications(receiverId, firstPage).readThrough();
    }

    private UUID save() {
        return notificationRepository
                .saveAndFlush(Notification.create(
                        receiverId, UUID.randomUUID(), NotificationKind.FOLLOW, "새 팔로우", "우디님이 팔로우했습니다.", null))
                .getId();
    }

    private boolean isRead(UUID id) {
        return notificationRepository.findById(id).orElseThrow().isRead();
    }
}
