package com.sprint.mopl.notification.adapter.web.dto;

import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.notification.application.dto.NotificationPageView;
import com.sprint.mopl.notification.application.dto.NotificationView;
import java.util.List;
import java.util.UUID;

/** 알림 목록 한 페이지. 공통 목록 응답에 안 읽은 개수와 읽음 기준을 더한다. */
public record NotificationListResponse(
        List<NotificationResponse> data,
        String nextCursor,
        UUID nextIdAfter,
        boolean hasNext,
        long totalCount,
        String sortBy,
        SortDirection sortDirection,
        long unreadCount,
        String readThrough) {

    public static NotificationListResponse from(NotificationPageView notifications) {
        CursorPageResponse<NotificationView> page = notifications.page();
        return new NotificationListResponse(
                page.data().stream().map(NotificationResponse::from).toList(),
                page.nextCursor(),
                page.nextIdAfter(),
                page.hasNext(),
                page.totalCount(),
                page.sortBy(),
                page.sortDirection(),
                notifications.unreadCount(),
                notifications.readThrough());
    }
}
