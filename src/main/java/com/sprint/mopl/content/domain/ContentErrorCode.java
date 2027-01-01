package com.sprint.mopl.content.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ContentErrorCode implements ErrorCode {
    CONTENT_NOT_FOUND(Level.WARN, HttpStatus.NOT_FOUND, "콘텐츠를 찾을 수 없습니다."),
    INVALID_CONTENT_TYPE(Level.WARN, HttpStatus.BAD_REQUEST, "지원하지 않는 콘텐츠 타입입니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
