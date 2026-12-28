package com.sprint.mopl.notification.adapter.web.dto;

import com.sprint.mopl.notification.application.dto.NotificationView;
import com.sprint.mopl.notification.domain.NotificationKind;
import java.time.Instant;
import java.util.UUID;

/** 알림 한 건. */
public record NotificationResponse(
        UUID id,
        UUID receiverId,
        UUID eventId,
        NotificationKind kind,
        String title,
        String content,
        UUID conversationId,
        Instant createdAt,
        Instant updatedAt,
        Instant readAt,
        boolean isRead,
        String level) {

    /** 지금은 모든 알림의 수준이 같아 DB에 저장하지 않는다. */
    private static final String LEVEL = "INFO";

    public static NotificationResponse from(NotificationView notification) {
        return new NotificationResponse(
                notification.id(),
                notification.receiverId(),
                notification.eventId(),
                notification.kind(),
                notification.title(),
                notification.body(),
                notification.conversationId(),
                notification.createdAt(),
                notification.updatedAt(),
                notification.readAt(),
                notification.readAt() != null,
                LEVEL);
    }
}
