package com.sprint.mopl.content.api;

import java.util.UUID;

/** 다른 모듈에 공개하는 작품 요약. 엔티티 대신 이 DTO를 넘긴다. */
public record ContentSummary(UUID id, String type, String title, String thumbnailUrl) {}
