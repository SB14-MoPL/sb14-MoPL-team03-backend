package com.sprint.mopl.watch.application.dto;

import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchRoom;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WatchRoomView(
        UUID id, UUID contentId, UUID hostId, String title, Instant createdAt, List<ViewingParticipation> members) {

    public static WatchRoomView of(WatchRoom room, List<ViewingParticipation> members) {
        return new WatchRoomView(
                room.getId(), room.getContentId(), room.getHostId(), room.getTitle(), room.getCreatedAt(), members);
    }
}
