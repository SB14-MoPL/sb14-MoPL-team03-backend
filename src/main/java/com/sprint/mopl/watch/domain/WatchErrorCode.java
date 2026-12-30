package com.sprint.mopl.watch.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum WatchErrorCode implements ErrorCode {
    ROOM_CLOSED(Level.WARN, HttpStatus.GONE, "이미 종료된 방입니다."),
    ALREADY_PARTICIPATING(Level.WARN, HttpStatus.CONFLICT, "이미 시청룸에 참여 중입니다."),
    PARTICIPATION_UNAVAILABLE(Level.ERROR, HttpStatus.SERVICE_UNAVAILABLE, "지금은 시청룸에 입장할 수 없습니다. 잠시 후 다시 시도해 주세요.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
