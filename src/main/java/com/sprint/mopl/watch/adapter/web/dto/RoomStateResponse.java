package com.sprint.mopl.watch.adapter.web.dto;

import com.sprint.mopl.watch.domain.ParticipationRole;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoomStateResponse(
        Room room, List<Member> members, List<Item> queue, Playback playback, long version, Instant returnDeadline) {

    public record Room(
            UUID id,
            UUID contentId,
            String contentTitle,
            String thumbnailUrl,
            String title,
            String displayTitle,
            UserSummary host,
            Instant createdAt,
            int participantCount,
            boolean hostWaiting) {}

    public record Member(UserSummary user, ParticipationRole role, MemberState state, Instant joinedAt) {}

    public record UserSummary(UUID userId, String name, String profileImageUrl) {}

    public record Item(UUID id, int position, Video video) {}

    public record Video(
            String youtubeVideoId, String title, String channel, String thumbnailUrl, int durationSeconds) {}

    public record Playback(UUID itemId, PlaybackState state, long positionMs, Instant changedAt, Instant serverTime) {}

    public enum MemberState {
        CONNECTED,
        WAITING
    }

    public enum PlaybackState {
        EMPTY,
        PAUSED,
        PLAYING,
        WAITING,
        ENDED
    }
}
