package com.sprint.mopl.watch.application.dto;

import com.sprint.mopl.user.api.UserSummary;
import com.sprint.mopl.watch.domain.ParticipationRole;
import java.time.Instant;

public record RoomMemberView(UserSummary user, ParticipationRole role, Instant joinedAt) {}
