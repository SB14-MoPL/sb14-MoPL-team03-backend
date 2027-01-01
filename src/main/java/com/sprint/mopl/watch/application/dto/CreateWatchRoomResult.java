package com.sprint.mopl.watch.application.dto;

import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchRoom;

public record CreateWatchRoomResult(WatchRoom room, ViewingParticipation participation) {}
