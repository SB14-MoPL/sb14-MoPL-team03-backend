package com.sprint.mopl.user.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
    EMAIL_DUPLICATED(Level.WARN, HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
