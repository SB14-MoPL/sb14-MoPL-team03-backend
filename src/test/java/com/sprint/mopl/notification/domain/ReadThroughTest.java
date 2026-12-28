package com.sprint.mopl.notification.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReadThroughTest {

    private static final UUID RECEIVER_ID = UUID.fromString("93085ad7-9d88-441c-9f34-841e55929a74");

    @Test
    @DisplayName("문자열로 바꾼 값을 다시 읽으면 같은 기준이 된다")
    void formatAndParse() {
        ReadThrough readThrough =
                new ReadThrough(RECEIVER_ID, Instant.parse("2026-12-28T00:00:00.123456Z"), UUID.randomUUID());

        assertThat(ReadThrough.parse(readThrough.format(), RECEIVER_ID)).isEqualTo(readThrough);
    }

    @Test
    @DisplayName("다른 회원의 기준이면 거절한다")
    void parseOtherReceiver() {
        assertInvalid(ReadThrough.empty(UUID.randomUUID()).format());
    }

    @Test
    @DisplayName("올바른 값 뒤에 구분자가 더 붙어 있으면 거절한다")
    void parseTrailingDelimiter() {
        assertInvalid(ReadThrough.empty(RECEIVER_ID).format() + "_");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                "잘못된 값",
                "93085ad7-9d88-441c-9f34-841e55929a74_어제_64473f20-aefa-4cad-81e0-b6c333a36f5c",
                "93085ad7-9d88-441c-9f34-841e55929a74_+10000-01-01T00:00:00Z_64473f20-aefa-4cad-81e0-b6c333a36f5c"
            })
    @DisplayName("형식이 틀리거나 다룰 수 없는 시각이면 거절한다")
    void parseInvalidValue(String value) {
        assertInvalid(value);
    }

    private void assertInvalid(String value) {
        assertThatThrownBy(() -> ReadThrough.parse(value, RECEIVER_ID))
                .hasFieldOrPropertyWithValue("errorCode", NotificationErrorCode.INVALID_READ_THROUGH);
    }
}
