package com.sprint.mopl.notification.application;

import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.notification.adapter.infra.NotificationQueryRepository;
import com.sprint.mopl.notification.application.dto.NotificationCursor;
import com.sprint.mopl.notification.application.dto.NotificationPageView;
import com.sprint.mopl.notification.application.dto.NotificationView;
import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.notification.domain.ReadThrough;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final NotificationQueryRepository notificationQueryRepository;

    /** 목록, 개수, 읽음 기준을 한 트랜잭션에서 조회해 같은 시점의 값을 준다. */
    @Transactional(readOnly = true)
    public NotificationPageView getNotifications(UUID receiverId, CursorRequest request) {
        // 1. 커서 다음 알림을 가져온다 — 다음 페이지가 있는지 보려고 하나 더 가져온다. 잘못된 커서는 NotificationCursor가 거절한다
        NotificationCursor cursor = NotificationCursor.from(request);
        List<NotificationView> notifications =
                notificationQueryRepository.findPage(receiverId, cursor, request.limit() + 1, request.sortDirection());

        // 2. 전체 개수와 안 읽은 개수를 센다
        long totalCount = notificationQueryRepository.countByReceiverId(receiverId);
        long unreadCount = notificationRepository.countByReceiverIdAndReadAtIsNull(receiverId);

        // 3. 가장 최근 알림을 읽음 기준으로 잡는다 — 알림이 없으면 빈 기준을 준다
        ReadThrough readThrough = findLatestReadThrough(receiverId);

        return NotificationPageView.of(notifications, request, totalCount, unreadCount, readThrough);
    }

    private ReadThrough findLatestReadThrough(UUID receiverId) {
        List<NotificationView> latest =
                notificationQueryRepository.findPage(receiverId, NotificationCursor.FIRST, 1, SortDirection.DESCENDING);
        if (latest.isEmpty()) {
            return ReadThrough.empty(receiverId);
        }
        NotificationView notification = latest.getFirst();
        return new ReadThrough(receiverId, notification.updatedAt(), notification.id());
    }
}
