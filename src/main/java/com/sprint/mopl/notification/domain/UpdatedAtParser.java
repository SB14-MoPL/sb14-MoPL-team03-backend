package com.sprint.mopl.notification.domain;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** 화면이 돌려준 수정 시각을 읽는다. DB에서 다룰 수 없는 시각은 형식 오류로 본다. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UpdatedAtParser {

    private static final Instant MIN = Instant.EPOCH;
    private static final Instant MAX = Instant.parse("9999-12-31T23:59:59Z");

    public static Instant parse(String value) {
        Instant updatedAt = Instant.parse(value);
        if (updatedAt.isBefore(MIN) || updatedAt.isAfter(MAX)) {
            throw new DateTimeParseException("허용 범위를 벗어난 시각입니다.", value, 0);
        }
        return updatedAt;
    }
}
