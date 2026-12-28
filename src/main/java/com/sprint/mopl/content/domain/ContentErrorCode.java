package com.sprint.mopl.content.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ContentErrorCode implements ErrorCode {
    CONTENT_NOT_FOUND(Level.WARN, HttpStatus.NOT_FOUND, "작품을 찾을 수 없습니다."),
    REVIEW_NOT_FOUND(Level.WARN, HttpStatus.NOT_FOUND, "리뷰를 찾을 수 없습니다."),
    REVIEW_ALREADY_EXISTS(Level.WARN, HttpStatus.CONFLICT, "이미 이 작품에 리뷰를 작성했습니다."),
    REVIEW_FORBIDDEN(Level.WARN, HttpStatus.FORBIDDEN, "본인이 작성한 리뷰만 변경할 수 있습니다."),
    INVALID_RATING(Level.WARN, HttpStatus.BAD_REQUEST, "평점은 1점부터 5점까지 줄 수 있습니다."),
    INVALID_REVIEW_BODY(Level.WARN, HttpStatus.BAD_REQUEST, "리뷰 내용은 1자 이상 1,000자 이하로 입력해 주세요.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
