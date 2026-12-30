package com.sprint.mopl.follow.adapter.web.dto;

import com.sprint.mopl.follow.domain.Follow;
import java.util.UUID;

/** @param id 팔로우 ID. 팔로우를 취소할 때 쓴다. */
public record FollowResponse(UUID id, UUID followerId, UUID followeeId) {

    public static FollowResponse from(Follow follow) {
        return new FollowResponse(follow.getId(), follow.getFollowerId(), follow.getFolloweeId());
    }
}
