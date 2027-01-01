package com.sprint.mopl.notification.domain;

import com.sprint.mopl.global.common.InstantParser;
import com.sprint.mopl.global.exception.MoplException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * 알림함을 열었을 때의 읽음 기준. 이 기준까지의 알림만 읽음으로 바꾼다.
 *
 * <p>화면에는 문자열로 주고, 화면은 받은 값을 그대로 돌려준다.
 */
public record ReadThrough(UUID receiverId, Instant updatedAt, UUID notificationId) {

    private static final String DELIMITER = "_";
    private static final UUID MIN_ID = new UUID(0, 0);

    /** 알림이 하나도 없을 때의 기준. 읽음 처리해도 바뀌는 알림이 없다. */
    public static ReadThrough empty(UUID receiverId) {
        return new ReadThrough(receiverId, Instant.EPOCH, MIN_ID);
    }

    /** 형식이 틀렸거나 다른 회원의 값이면 거절한다. */
    public static ReadThrough parse(String value, UUID receiverId) {
        ReadThrough readThrough = parse(value);
        if (!readThrough.receiverId.equals(receiverId)) {
            throw invalidReadThrough();
        }
        return readThrough;
    }

    public String format() {
        return String.join(DELIMITER, receiverId.toString(), updatedAt.toString(), notificationId.toString());
    }

    private static ReadThrough parse(String value) {
        String[] parts = value.split(DELIMITER, -1);
        if (parts.length != 3) {
            throw invalidReadThrough();
        }
        try {
            return new ReadThrough(UUID.fromString(parts[0]), InstantParser.parse(parts[1]), UUID.fromString(parts[2]));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw invalidReadThrough();
        }
    }

    private static MoplException invalidReadThrough() {
        return new MoplException(NotificationErrorCode.INVALID_READ_THROUGH);
    }
}
