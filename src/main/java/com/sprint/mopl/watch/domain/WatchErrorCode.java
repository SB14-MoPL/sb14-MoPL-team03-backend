package com.sprint.mopl.watch.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum WatchErrorCode implements ErrorCode {
    ROOM_CLOSED(Level.WARN, HttpStatus.GONE, "이미 종료된 방입니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
