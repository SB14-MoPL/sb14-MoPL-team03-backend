package com.sprint.mopl.chat.application.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * 내가 보는 대화방 하나.
 *
 * @param lastReadMessageId 내가 마지막으로 읽은 쪽지. 읽은 적이 없으면 null이다.
 * @param hasUnread 상대가 보낸 쪽지 중 아직 안 읽은 것이 있는지
 */
public record ConversationView(
        UUID id,
        ChatMemberView me,
        ChatMemberView partner,
        DirectMessageView lastMessage,
        Instant lastMessageAt,
        UUID lastReadMessageId,
        boolean hasUnread) {

    public ChatMemberView lastMessageSender() {
        return isLastMessageMine() ? me : partner;
    }

    public ChatMemberView lastMessageReceiver() {
        return isLastMessageMine() ? partner : me;
    }

    private boolean isLastMessageMine() {
        return lastMessage.senderId().equals(me.id());
    }
}
