package com.sprint.mopl.watch.application;

import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.watch.application.dto.WatchRoomView;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.application.required.WatchRoomRepository;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import com.sprint.mopl.watch.domain.WatchRoom;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class WatchRoomQueryService {
    private final WatchRoomRepository watchRoomRepository;
    private final ViewingParticipationStorePort participationStorePort;

    @Transactional(readOnly = true)
    public WatchRoomView getState(UUID roomId, UUID userId) {
        WatchRoom watchRoom = watchRoomRepository
                .findById(roomId)
                .orElseThrow(() -> new MoplException(WatchErrorCode.ROOM_NOT_FOUND));
        watchRoom.validateOpen();

        List<ViewingParticipation> members = participationStorePort.findMembers(roomId);
        boolean isMember = members.stream().anyMatch(participation -> userId.equals(participation.userId()));

        if (!isMember) throw new MoplException(WatchErrorCode.NOT_MEMBER);

        return WatchRoomView.of(watchRoom, members);
    }
}
