package com.sprint.mopl.content.domain;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 작품 유형. DB와 API에는 {@code value}를 쓴다. */
@Getter
@RequiredArgsConstructor
public enum ContentType {
    MOVIE("movie"),
    TV_SERIES("tvSeries"),
    SPORT("sport");

    @EnumeratedValue
    private final String value;
}
