package com.sprint.mopl.watch.application;

import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.watch.application.command.CreateWatchRoomCommand;
import com.sprint.mopl.watch.application.dto.CreateWatchRoomResult;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.application.required.WatchRoomRepository;
import com.sprint.mopl.watch.domain.ParticipationRole;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import com.sprint.mopl.watch.domain.WatchRoom;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
public class WatchRoomCommandService {

    private final WatchRoomRepository watchRoomRepository;
    private final ViewingParticipationStorePort participationStore;
    private final Clock clock;

    @Transactional
    public CreateWatchRoomResult create(CreateWatchRoomCommand command) {

        WatchRoom watchRoom = watchRoomRepository.saveAndFlush(
                WatchRoom.create(command.contentId(), command.hostId(), command.title()));

        ViewingParticipation participation = ViewingParticipation.create(
                command.hostId(), watchRoom.getId(), command.connectionId(), ParticipationRole.HOST, clock.instant());
        boolean entered = participationStore.enter(participation);
        if (!entered) throw new MoplException(WatchErrorCode.ALREADY_PARTICIPATING);

        cancelEntryOnRollback(participation);

        return new CreateWatchRoomResult(watchRoom, participation);
    }

    private void cancelEntryOnRollback(ViewingParticipation participation) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) participationStore.cancelEntry(participation);
            }
        });
    }
}
