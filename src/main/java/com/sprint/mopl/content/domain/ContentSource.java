package com.sprint.mopl.content.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ContentSource {
    ADMIN("ADMIN"),
    TMDB("TMDB"),
    SPORTS_DB("SPORTS_DB");

    private final String value;
}
