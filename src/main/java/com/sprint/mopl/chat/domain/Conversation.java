package com.sprint.mopl.chat.domain;

import com.sprint.mopl.global.common.BaseEntity;
import com.sprint.mopl.global.exception.MoplException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 두 회원의 쪽지가 모이는 대화방. 누가 먼저 보내든 한 쌍에 하나다. */
@Getter
@Entity
@Table(name = "conversations")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversation extends BaseEntity {

    /** 두 회원 중 ID가 작은 쪽 */
    @Column(nullable = false, updatable = false)
    private UUID userLow;

    /** 두 회원 중 ID가 큰 쪽 */
    @Column(nullable = false, updatable = false)
    private UUID userHigh;

    /** 마지막 쪽지를 보낸 시각. 목록은 이 순서로 보여준다. */
    private Instant lastMessageAt;

    public static Conversation create(UUID senderId, UUID receiverId) {
        if (senderId.equals(receiverId)) {
            throw new MoplException(ChatErrorCode.SELF_CONVERSATION);
        }
        boolean senderIsLow = isLowerThan(senderId, receiverId);
        Conversation conversation = new Conversation();
        conversation.userLow = senderIsLow ? senderId : receiverId;
        conversation.userHigh = senderIsLow ? receiverId : senderId;
        return conversation;
    }

    public void updateLastMessageAt(Instant sentAt) {
        this.lastMessageAt = sentAt;
    }

    /** UUID.compareTo는 부호를 따져 DB의 크기 비교와 다를 수 있으므로 문자열로 비교한다. */
    private static boolean isLowerThan(UUID id, UUID other) {
        return id.toString().compareTo(other.toString()) < 0;
    }
}
