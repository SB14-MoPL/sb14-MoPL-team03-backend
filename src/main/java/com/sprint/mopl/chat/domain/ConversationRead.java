package com.sprint.mopl.chat.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 회원이 대화방에서 어디까지 읽었는지. 대화방과 회원마다 하나다. */
@Getter
@Entity
@Table(name = "conversation_reads")
@IdClass(ConversationRead.Key.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConversationRead {

    @Id
    private UUID conversationId;

    @Id
    private UUID userId;

    /** 마지막으로 읽은 쪽지의 ID */
    private UUID lastReadId;

    private Instant readAt;

    public static ConversationRead create(UUID conversationId, UUID userId, UUID lastReadId, Instant readAt) {
        ConversationRead read = new ConversationRead();
        read.conversationId = conversationId;
        read.userId = userId;
        read.lastReadId = lastReadId;
        read.readAt = readAt;
        return read;
    }

    /** 대화방과 회원을 묶은 기본 키 */
    public record Key(UUID conversationId, UUID userId) implements Serializable {}
}
