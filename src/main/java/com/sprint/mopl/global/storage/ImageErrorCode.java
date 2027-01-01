package com.sprint.mopl.global.storage;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ImageErrorCode implements ErrorCode {
    EMPTY_IMAGE(Level.WARN, HttpStatus.BAD_REQUEST, "이미지 파일이 비어 있습니다."),
    IMAGE_TOO_LARGE(Level.WARN, HttpStatus.BAD_REQUEST, "이미지는 5MB까지 올릴 수 있습니다."),
    UNSUPPORTED_IMAGE_FORMAT(Level.WARN, HttpStatus.BAD_REQUEST, "JPG, PNG, WebP 이미지만 올릴 수 있습니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
