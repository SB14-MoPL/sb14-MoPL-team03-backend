package com.sprint.mopl.chat.adapter.web.dto;

import com.sprint.mopl.chat.application.dto.ConversationView;
import java.util.UUID;

/**
 * 대화방 하나.
 *
 * @param with 대화 상대
 * @param lastestMessage 마지막 쪽지. 철자는 API 명세를 따른다.
 */
public record ConversationResponse(
        UUID id,
        ChatMemberResponse with,
        DirectMessageResponse lastestMessage,
        boolean hasUnread,
        UUID lastReadMessageId) {

    public static ConversationResponse from(ConversationView conversation) {
        return new ConversationResponse(
                conversation.id(),
                ChatMemberResponse.from(conversation.partner()),
                DirectMessageResponse.of(
                        conversation.lastMessage(),
                        conversation.lastMessageSender(),
                        conversation.lastMessageReceiver()),
                conversation.hasUnread(),
                conversation.lastReadMessageId());
    }
}
