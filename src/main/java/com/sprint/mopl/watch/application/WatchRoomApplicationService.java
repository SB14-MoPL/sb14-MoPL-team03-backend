package com.sprint.mopl.watch.application;

import com.sprint.mopl.user.api.UserSummary;
import com.sprint.mopl.user.api.port.UserQueryPort;
import com.sprint.mopl.watch.application.dto.RoomMemberView;
import com.sprint.mopl.watch.application.dto.RoomStateView;
import com.sprint.mopl.watch.application.dto.WatchRoomView;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WatchRoomApplicationService {

    private final WatchRoomQueryService watchRoomQueryService;
    private final UserQueryPort userQueryPort;
    private final Clock clock;

    public RoomStateView getState(UUID roomId, UUID userId) {
        WatchRoomView room = watchRoomQueryService.getState(roomId, userId);
        Map<UUID, UserSummary> users = findUsers(room.members());

        List<RoomMemberView> members = new ArrayList<>();
        for (ViewingParticipation member : room.members()) {
            UserSummary user = users.get(member.userId());
            members.add(new RoomMemberView(user, member.role(), member.joinedAt()));
        }

        UserSummary host = users.get(room.hostId());
        return new RoomStateView(
                room.id(), room.contentId(), room.title(), room.createdAt(), host, members, clock.instant());
    }

    private Map<UUID, UserSummary> findUsers(List<ViewingParticipation> members) {
        List<UUID> userIds = new ArrayList<>();
        for (ViewingParticipation member : members) {
            userIds.add(member.userId());
        }

        Map<UUID, UserSummary> users = new HashMap<>();
        for (UserSummary user : userQueryPort.findSummaries(userIds)) {
            users.put(user.id(), user);
        }
        return users;
    }
}
