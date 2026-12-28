package com.sprint.mopl.notification.application.dto;

import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.exception.CommonErrorCode;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.notification.domain.UpdatedAtParser;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.UUID;

/** 앞 페이지 마지막 알림의 위치. 이 알림 다음부터 조회한다. */
public record NotificationCursor(Instant updatedAt, UUID id) {

    /** 첫 페이지. 앞 알림이 없다. */
    public static final NotificationCursor FIRST = new NotificationCursor(null, null);

    /** 형식이 틀렸거나 커서와 보조 커서 중 하나만 있으면 거절한다. */
    public static NotificationCursor from(CursorRequest request) {
        if (request.cursor() == null && request.idAfter() == null) {
            return FIRST;
        }
        if (request.cursor() == null || request.idAfter() == null) {
            throw invalidCursor();
        }
        try {
            return new NotificationCursor(UpdatedAtParser.parse(request.cursor()), request.idAfter());
        } catch (DateTimeParseException e) {
            throw invalidCursor();
        }
    }

    public boolean isFirst() {
        return updatedAt == null;
    }

    private static MoplException invalidCursor() {
        return new MoplException(CommonErrorCode.INVALID_REQUEST, Map.of("cursor", "커서가 올바르지 않습니다."));
    }
}
