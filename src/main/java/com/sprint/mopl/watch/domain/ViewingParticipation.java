package com.sprint.mopl.watch.domain;

import java.time.Instant;
import java.util.UUID;

public record ViewingParticipation(
        UUID participationId, UUID userId, UUID roomId, UUID connectionId, ParticipationRole role, Instant joinedAt) {

    public static ViewingParticipation create(
            UUID userId, UUID roomId, UUID connectionId, ParticipationRole role, Instant joinedAt) {
        return new ViewingParticipation(UUID.randomUUID(), userId, roomId, connectionId, role, joinedAt);
    }
}
