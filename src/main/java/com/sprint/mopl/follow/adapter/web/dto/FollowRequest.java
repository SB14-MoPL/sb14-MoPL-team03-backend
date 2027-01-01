package com.sprint.mopl.follow.adapter.web.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** @param followeeId 팔로우할 회원 */
public record FollowRequest(@NotNull UUID followeeId) {}
