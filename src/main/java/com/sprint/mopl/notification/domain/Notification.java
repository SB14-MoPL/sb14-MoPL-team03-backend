package com.sprint.mopl.notification.domain;

import com.sprint.mopl.global.common.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** 회원 한 명이 받은 알림. 수신자와 대화방은 ID로만 참조한다. */
@Getter
@Entity
@Table(name = "notifications")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseUpdatableEntity {

    @Column(nullable = false, updatable = false)
    private UUID receiverId;

    /** 알림을 만든 사건의 ID. 같은 사건은 회원마다 한 번만 저장한다. */
    @Column(nullable = false)
    private UUID eventId;

    /** DM에만 있다. */
    @Column(updatable = false)
    private UUID conversationId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, updatable = false, length = 30)
    private NotificationKind kind;

    @Column(nullable = false, columnDefinition = "text")
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String body;

    /** 처음 읽은 시각. 안 읽었으면 null이다. */
    private Instant readAt;

    /** @param conversationId 쪽지 알림이면 대화방 ID, 아니면 null */
    public static Notification create(
            UUID receiverId, UUID eventId, NotificationKind kind, String title, String body, UUID conversationId) {
        if ((kind == NotificationKind.DM) != (conversationId != null)) {
            throw new IllegalArgumentException("대화방 ID는 쪽지 알림에만 있어야 합니다.");
        }
        Notification notification = new Notification();
        notification.receiverId = receiverId;
        notification.eventId = eventId;
        notification.kind = kind;
        notification.title = title;
        notification.body = body;
        notification.conversationId = conversationId;
        return notification;
    }

    public boolean isRead() {
        return readAt != null;
    }
}
