package com.sprint.mopl.chat.adapter.web.dto;

import com.sprint.mopl.chat.application.dto.ChatMemberView;
import java.util.UUID;

/** 대화에 보여줄 회원의 이름과 사진. API 명세의 {@code UserSummary}다. */
public record ChatMemberResponse(UUID userId, String name, String profileImageUrl) {

    public static ChatMemberResponse from(ChatMemberView member) {
        return new ChatMemberResponse(member.id(), member.name(), member.profileImageUrl());
    }
}
