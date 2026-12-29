package com.sprint.mopl.notification.application.dto;

import com.sprint.mopl.notification.domain.NotificationKind;
import java.time.Instant;
import java.util.UUID;

/** 알림 목록의 한 건. */
public record NotificationView(
        UUID id,
        UUID receiverId,
        UUID eventId,
        NotificationKind kind,
        String title,
        String body,
        UUID conversationId,
        Instant createdAt,
        Instant updatedAt,
        Instant readAt) {}
