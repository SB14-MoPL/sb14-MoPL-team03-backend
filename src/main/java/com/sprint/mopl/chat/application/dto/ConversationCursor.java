package com.sprint.mopl.chat.application.dto;

import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.InstantParser;
import com.sprint.mopl.global.exception.CommonErrorCode;
import com.sprint.mopl.global.exception.MoplException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.UUID;

/** 앞 페이지 마지막 대화방의 위치. 이 대화방 다음부터 조회한다. */
public record ConversationCursor(Instant lastMessageAt, UUID id) {

    /** 첫 페이지. 앞 대화방이 없다. */
    public static final ConversationCursor FIRST = new ConversationCursor(null, null);

    /** 형식이 틀렸거나 커서와 보조 커서 중 하나만 있으면 거절한다. */
    public static ConversationCursor from(CursorRequest request) {
        if (request.cursor() == null && request.idAfter() == null) {
            return FIRST;
        }
        if (request.cursor() == null || request.idAfter() == null) {
            throw invalidCursor();
        }
        try {
            return new ConversationCursor(InstantParser.parse(request.cursor()), request.idAfter());
        } catch (DateTimeParseException e) {
            throw invalidCursor();
        }
    }

    public boolean isFirst() {
        return lastMessageAt == null;
    }

    private static MoplException invalidCursor() {
        return new MoplException(CommonErrorCode.INVALID_REQUEST, Map.of("cursor", "커서가 올바르지 않습니다."));
    }
}
