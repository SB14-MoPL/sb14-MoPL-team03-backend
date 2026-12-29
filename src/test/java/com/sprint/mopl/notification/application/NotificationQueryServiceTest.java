package com.sprint.mopl.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.global.exception.CommonErrorCode;
import com.sprint.mopl.notification.application.dto.NotificationPageView;
import com.sprint.mopl.notification.application.dto.NotificationView;
import com.sprint.mopl.notification.domain.Notification;
import com.sprint.mopl.notification.domain.NotificationKind;
import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.notification.domain.ReadThrough;
import com.sprint.mopl.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class NotificationQueryServiceTest {

    @Autowired
    NotificationQueryService notificationQueryService;

    @Autowired
    NotificationRepository notificationRepository;

    private final UUID receiverId = UUID.randomUUID();

    @Test
    @DisplayName("응답의 커서로 다음 페이지를 이어 받고 읽음 기준은 항상 가장 최근 알림이다")
    void getNotificationsWithNextCursor() {
        UUID first = save();
        UUID second = save();
        UUID third = save();

        NotificationPageView page1 = notificationQueryService.getNotifications(receiverId, request(null, null));
        NotificationPageView page2 = notificationQueryService.getNotifications(
                receiverId, request(page1.page().nextCursor(), page1.page().nextIdAfter()));

        assertThat(page1.page().data()).extracting(NotificationView::id).containsExactly(third, second);
        assertThat(page1.page().hasNext()).isTrue();
        assertThat(page1.page().totalCount()).isEqualTo(3);
        assertThat(page1.unreadCount()).isEqualTo(3);
        assertThat(page2.page().data()).extracting(NotificationView::id).containsExactly(first);
        assertThat(page2.page().hasNext()).isFalse();
        assertThat(ReadThrough.parse(page1.readThrough(), receiverId).notificationId())
                .isEqualTo(third);
        assertThat(page2.readThrough()).isEqualTo(page1.readThrough());
    }

    @Test
    @DisplayName("알림이 없어도 읽음 기준을 준다")
    void getNotificationsWhenEmpty() {
        NotificationPageView result = notificationQueryService.getNotifications(receiverId, request(null, null));

        assertThat(result.page().data()).isEmpty();
        assertThat(result.unreadCount()).isZero();
        assertThat(ReadThrough.parse(result.readThrough(), receiverId)).isEqualTo(ReadThrough.empty(receiverId));
    }

    @Test
    @DisplayName("커서 형식이 틀리거나 다룰 수 없는 시각이거나 두 커서 중 하나만 있으면 거절한다")
    void getNotificationsWithInvalidCursor() {
        assertInvalid(request("잘못된 값", UUID.randomUUID()));
        assertInvalid(request("+10000-01-01T00:00:00Z", UUID.randomUUID()));
        assertInvalid(request("2026-12-28T00:00:00Z", null));
        assertInvalid(request(null, UUID.randomUUID()));
    }

    private void assertInvalid(CursorRequest request) {
        assertThatThrownBy(() -> notificationQueryService.getNotifications(receiverId, request))
                .hasFieldOrPropertyWithValue("errorCode", CommonErrorCode.INVALID_REQUEST);
    }

    private CursorRequest request(String cursor, UUID idAfter) {
        return new CursorRequest(cursor, idAfter, 2, SortDirection.DESCENDING);
    }

    private UUID save() {
        return notificationRepository
                .saveAndFlush(Notification.create(
                        receiverId, UUID.randomUUID(), NotificationKind.FOLLOW, "새 팔로우", "우디님이 팔로우했습니다.", null))
                .getId();
    }
}
