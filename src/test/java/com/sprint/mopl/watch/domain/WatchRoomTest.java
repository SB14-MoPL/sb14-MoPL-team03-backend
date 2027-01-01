package com.sprint.mopl.watch.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WatchRoomTest {

    private static final UUID CONTENT_ID = UUID.randomUUID();
    private static final UUID HOST_ID = UUID.randomUUID();
    private static final Instant CLOSED_AT = Instant.parse("2027-01-05T11:00:00Z");

    @Test
    @DisplayName("방을 만들면 열린 상태이고 종료 시각과 사유가 없다")
    void create() {
        WatchRoom room = WatchRoom.create(CONTENT_ID, HOST_ID, "토이 스토리 같이 봐요");

        assertThat(room.getContentId()).isEqualTo(CONTENT_ID);
        assertThat(room.getHostId()).isEqualTo(HOST_ID);
        assertThat(room.getTitle()).isEqualTo("토이 스토리 같이 봐요");
        assertThat(room.getStatus()).isEqualTo(WatchRoomStatus.OPEN);
        assertThat(room.isClosed()).isFalse();
        assertThat(room.getClosedAt()).isNull();
        assertThat(room.getCloseReason()).isNull();
    }

    @Test
    @DisplayName("제목 없이 방을 만들 수 있다")
    void createWithoutTitle() {
        assertThat(WatchRoom.create(CONTENT_ID, HOST_ID, null).getTitle()).isNull();
    }

    @Test
    @DisplayName("방을 끝내면 닫힌 상태가 되고 종료 시각과 사유가 남는다")
    void close() {
        WatchRoom room = WatchRoom.create(CONTENT_ID, HOST_ID, null);

        room.close(CloseReason.HOST_CLOSED, CLOSED_AT);

        assertThat(room.isClosed()).isTrue();
        assertThat(room.getCloseReason()).isEqualTo(CloseReason.HOST_CLOSED);
        assertThat(room.getClosedAt()).isEqualTo(CLOSED_AT);
    }

    @Test
    @DisplayName("이미 끝난 방은 다시 끝낼 수 없고 처음 종료 시각과 사유를 유지한다")
    void closeTwice() {
        WatchRoom room = WatchRoom.create(CONTENT_ID, HOST_ID, null);
        room.close(CloseReason.HOST_CLOSED, CLOSED_AT);

        assertThatThrownBy(() -> room.close(CloseReason.HOST_TIMEOUT, CLOSED_AT.plusSeconds(30)))
                .hasFieldOrPropertyWithValue("errorCode", WatchErrorCode.ROOM_CLOSED);

        assertThat(room.getCloseReason()).isEqualTo(CloseReason.HOST_CLOSED);
        assertThat(room.getClosedAt()).isEqualTo(CLOSED_AT);
    }
}
