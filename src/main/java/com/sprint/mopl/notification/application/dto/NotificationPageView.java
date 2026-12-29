package com.sprint.mopl.notification.application.dto;

import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.notification.domain.ReadThrough;
import java.util.List;

/** 알림 목록 한 페이지와 안 읽은 개수, 읽음 기준. */
public record NotificationPageView(CursorPageResponse<NotificationView> page, long unreadCount, String readThrough) {

    /** API 명세의 고정 값. 실제 정렬 기준은 수정 시각이다. */
    private static final String SORT_BY = "createdAt";

    public static NotificationPageView of(
            List<NotificationView> notifications,
            CursorRequest request,
            long totalCount,
            long unreadCount,
            ReadThrough readThrough) {
        CursorPageResponse<NotificationView> page = CursorPageResponse.of(
                notifications,
                request.limit(),
                totalCount,
                notification -> notification.updatedAt().toString(),
                NotificationView::id,
                SORT_BY,
                request.sortDirection());
        return new NotificationPageView(page, unreadCount, readThrough.format());
    }
}
