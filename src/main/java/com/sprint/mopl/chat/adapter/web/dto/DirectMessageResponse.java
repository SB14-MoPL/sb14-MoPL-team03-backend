package com.sprint.mopl.chat.adapter.web.dto;

import com.sprint.mopl.chat.application.dto.ChatMemberView;
import com.sprint.mopl.chat.application.dto.DirectMessageView;
import java.time.Instant;
import java.util.UUID;

/** 쪽지 한 건. */
public record DirectMessageResponse(
        UUID id,
        UUID conversationId,
        ChatMemberResponse sender,
        ChatMemberResponse receiver,
        String content,
        Instant createdAt) {

    public static DirectMessageResponse of(DirectMessageView message, ChatMemberView sender, ChatMemberView receiver) {
        return new DirectMessageResponse(
                message.id(),
                message.conversationId(),
                ChatMemberResponse.from(sender),
                ChatMemberResponse.from(receiver),
                message.body(),
                message.createdAt());
    }
}
