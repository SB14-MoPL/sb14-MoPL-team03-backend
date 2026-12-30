package com.sprint.mopl.chat.application.dto;

import java.time.Instant;
import java.util.UUID;

/** 앞 페이지 마지막 대화방의 위치. 이 대화방 다음부터 조회한다. */
public record ConversationCursor(Instant lastMessageAt, UUID id) {

    /** 첫 페이지. 앞 대화방이 없다. */
    public static final ConversationCursor FIRST = new ConversationCursor(null, null);

    public boolean isFirst() {
        return lastMessageAt == null;
    }
}
