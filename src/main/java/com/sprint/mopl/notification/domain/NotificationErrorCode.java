package com.sprint.mopl.notification.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum NotificationErrorCode implements ErrorCode {
    INVALID_READ_THROUGH(Level.WARN, HttpStatus.BAD_REQUEST, "알림 읽음 기준값이 올바르지 않습니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
