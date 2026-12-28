package com.sprint.mopl.user.adapter.web.dto;

import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRole;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id, Instant createdAt, String email, String name, String profileImageUrl, UserRole role, boolean locked) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getCreatedAt(),
                user.getEmail(),
                user.getName(),
                user.getProfileImageUrl(),
                user.getRole(),
                user.isLocked());
    }
}
