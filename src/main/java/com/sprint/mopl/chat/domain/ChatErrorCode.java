package com.sprint.mopl.chat.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ChatErrorCode implements ErrorCode {
    SELF_CONVERSATION(Level.WARN, HttpStatus.BAD_REQUEST, "자기 자신과는 대화할 수 없습니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
