package com.sprint.mopl.global.common;

import java.util.UUID;

/**
 * Redis 키 이름을 만드는 곳. 기준은 {@code docs/architecture.md}의 Redis 키 표다.
 */
public final class RedisKeys {

    private RedisKeys() {}

    /** 로그인 세션: {@code session:{userId}} */
    public static String session(UUID userId) {
        return "session:" + userId;
    }

    /** 비밀번호 재요청 제한: {@code reset:{emailKey}} */
    public static String reset(String emailKey) {
        return "reset:" + emailKey;
    }

    /** 회원이 참여 중인 방: {@code presence:{userId}} */
    public static String presence(UUID userId) {
        return "presence:" + userId;
    }

    /** 방의 참여자: {@code members:{roomId}} */
    public static String members(UUID roomId) {
        return "members:" + roomId;
    }

    /** 재생 사본: {@code playback:{roomId}} */
    public static String playback(UUID roomId) {
        return "playback:" + roomId;
    }

    /** 방장 복귀 대기: {@code host-wait:{roomId}} */
    public static String hostWait(UUID roomId) {
        return "host-wait:" + roomId;
    }

    /** 공개 채팅: {@code public-chat:{type}} */
    public static String publicChat(String type) {
        return "public-chat:" + type;
    }
}
