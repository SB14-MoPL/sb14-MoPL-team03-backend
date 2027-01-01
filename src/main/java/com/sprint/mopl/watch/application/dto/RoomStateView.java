package com.sprint.mopl.watch.application.dto;

import com.sprint.mopl.user.api.UserSummary;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoomStateView(
        UUID roomId,
        UUID contentId,
        String title,
        Instant createdAt,
        UserSummary host,
        List<RoomMemberView> members,
        Instant checkedAt) {}
