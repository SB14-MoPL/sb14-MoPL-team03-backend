package com.sprint.mopl.watch.adapter.web.dto;

import com.sprint.mopl.watch.application.dto.RoomMemberView;
import com.sprint.mopl.watch.application.dto.RoomStateView;
import com.sprint.mopl.watch.domain.ParticipationRole;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoomStateResponse(
        Room room, List<Member> members, List<Item> queue, Playback playback, long version, Instant returnDeadline) {

    public static RoomStateResponse from(RoomStateView state) {
        return new RoomStateResponse(
                Room.from(state),
                state.members().stream().map(Member::from).toList(),
                List.of(),
                Playback.empty(state.createdAt(), state.checkedAt()),
                0,
                null);
    }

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
            boolean hostWaiting) {

        private static Room from(RoomStateView state) {
            return new Room(
                    state.roomId(),
                    state.contentId(),
                    null,
                    null,
                    state.title(),
                    state.title(),
                    UserSummary.from(state.host()),
                    state.createdAt(),
                    state.members().size(),
                    false);
        }
    }

    public record Member(UserSummary user, ParticipationRole role, MemberState state, Instant joinedAt) {

        private static Member from(RoomMemberView member) {
            return new Member(UserSummary.from(member.user()), member.role(), MemberState.CONNECTED, member.joinedAt());
        }
    }

    public record UserSummary(UUID userId, String name, String profileImageUrl) {

        private static UserSummary from(com.sprint.mopl.user.api.UserSummary user) {
            return new UserSummary(user.id(), user.name(), user.profileImageUrl());
        }
    }

    public record Item(UUID id, int position, Video video) {}

    public record Video(
            String youtubeVideoId, String title, String channel, String thumbnailUrl, int durationSeconds) {}

    public record Playback(UUID itemId, PlaybackState state, long positionMs, Instant changedAt, Instant serverTime) {

        private static Playback empty(Instant changedAt, Instant serverTime) {
            return new Playback(null, PlaybackState.EMPTY, 0, changedAt, serverTime);
        }
    }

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
