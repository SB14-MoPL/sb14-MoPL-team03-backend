package com.sprint.mopl.watch.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CloseReason {
    HOST_CLOSED("방장이 방을 끝냄"),
    HOST_TIMEOUT("방장이 30초 안에 돌아오지 않음"),
    HOST_SIGNED_OUT("방장의 로그인 세션이 끝남"),
    HOST_LOCKED("방장 계정이 잠김"),
    CONTENT_DELETED("작품이 삭제됨");

    private final String description;
}
