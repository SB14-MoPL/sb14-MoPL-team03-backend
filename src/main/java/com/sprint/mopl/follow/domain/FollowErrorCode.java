package com.sprint.mopl.follow.domain;

import com.sprint.mopl.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum FollowErrorCode implements ErrorCode {
    SELF_FOLLOW(Level.WARN, HttpStatus.BAD_REQUEST, "자기 자신은 팔로우할 수 없습니다."),
    FOLLOWEE_NOT_FOUND(Level.WARN, HttpStatus.NOT_FOUND, "팔로우할 회원을 찾을 수 없습니다."),
    FOLLOWEE_LOCKED(Level.WARN, HttpStatus.CONFLICT, "지금은 팔로우할 수 없는 회원입니다."),
    ALREADY_FOLLOWING(Level.WARN, HttpStatus.CONFLICT, "이미 팔로우한 회원입니다."),
    FOLLOW_NOT_FOUND(Level.WARN, HttpStatus.NOT_FOUND, "팔로우를 찾을 수 없습니다."),
    NOT_MY_FOLLOW(Level.WARN, HttpStatus.FORBIDDEN, "내가 시작한 팔로우만 취소할 수 있습니다.");

    private final Level level;
    private final HttpStatus status;
    private final String message;
}
