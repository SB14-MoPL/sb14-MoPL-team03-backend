package com.sprint.mopl.chat.domain;

import com.sprint.mopl.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 대화방에 보낸 쪽지. 받는 회원은 저장하지 않으며, 대화방의 나머지 한 명이다. */
@Getter
@Entity
@Table(name = "direct_messages")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DirectMessage extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID conversationId;

    @Column(nullable = false, updatable = false)
    private UUID senderId;

    /** 쪽지의 순서. DB가 저장할 때 매기므로, 방금 저장한 객체에는 값이 없고 다시 조회해야 보인다. */
    @Column(insertable = false, updatable = false)
    private Long seq;

    @Column(nullable = false, updatable = false, length = 500)
    private String body;

    public static DirectMessage create(UUID conversationId, UUID senderId, String body) {
        DirectMessage message = new DirectMessage();
        message.conversationId = conversationId;
        message.senderId = senderId;
        message.body = body;
        return message;
    }
}
