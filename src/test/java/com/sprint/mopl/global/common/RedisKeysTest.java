package com.sprint.mopl.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RedisKeysTest {

    private static final String ID = "0197f3a0-0000-7000-8000-000000000001";
    private static final UUID UUID_VALUE = UUID.fromString(ID);

    @Test
    @DisplayName("로그인 세션 키")
    void session() {
        assertThat(RedisKeys.session(UUID_VALUE)).isEqualTo("session:" + ID);
    }

    @Test
    @DisplayName("비밀번호 재요청 제한 키")
    void reset() {
        assertThat(RedisKeys.reset("abc123")).isEqualTo("reset:abc123");
    }

    @Test
    @DisplayName("회원이 참여 중인 방 키")
    void presence() {
        assertThat(RedisKeys.presence(UUID_VALUE)).isEqualTo("presence:" + ID);
    }

    @Test
    @DisplayName("방의 참여자 키")
    void members() {
        assertThat(RedisKeys.members(UUID_VALUE)).isEqualTo("members:" + ID);
    }

    @Test
    @DisplayName("재생 사본 키")
    void playback() {
        assertThat(RedisKeys.playback(UUID_VALUE)).isEqualTo("playback:" + ID);
    }

    @Test
    @DisplayName("방장 복귀 대기 키")
    void hostWait() {
        assertThat(RedisKeys.hostWait(UUID_VALUE)).isEqualTo("host-wait:" + ID);
    }

    @Test
    @DisplayName("유형별 공개 채팅 키")
    void publicChat() {
        assertThat(RedisKeys.publicChat("tvSeries")).isEqualTo("public-chat:tvSeries");
    }
}
