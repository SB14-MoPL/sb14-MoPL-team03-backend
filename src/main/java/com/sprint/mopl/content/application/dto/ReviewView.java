package com.sprint.mopl.content.application.dto;

import java.util.UUID;

/** 작품 제목을 함께 담은 리뷰 조회 결과. */
public record ReviewView(UUID id, UUID contentId, String contentTitle, UUID authorId, int rating, String body) {}
