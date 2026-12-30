package com.sprint.mopl.chat.adapter.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 대화방 목록의 검색 조건.
 *
 * @param keywordLike 상대 이름에 들어 있는 글자. 없으면 모두 조회한다.
 * @param sortBy API 명세가 {@code createdAt}만 받는다. 실제로는 마지막 쪽지 시각으로 정렬한다.
 */
public record ConversationSearchRequest(
        @Size(max = 50) String keywordLike,
        @NotNull @Pattern(regexp = "createdAt") String sortBy) {}
