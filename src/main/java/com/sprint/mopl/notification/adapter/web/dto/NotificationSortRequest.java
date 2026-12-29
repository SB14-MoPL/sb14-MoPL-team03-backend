package com.sprint.mopl.notification.adapter.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** API 명세의 고정 값만 받는다. 실제 정렬 기준은 수정 시각이다. */
public record NotificationSortRequest(
        @NotNull @Pattern(regexp = "createdAt") String sortBy) {}
