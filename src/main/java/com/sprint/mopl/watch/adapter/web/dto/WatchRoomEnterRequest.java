package com.sprint.mopl.watch.adapter.web.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record WatchRoomEnterRequest(
        @NotNull(message = "연결 ID가 필요합니다.") UUID connectionId) {}
