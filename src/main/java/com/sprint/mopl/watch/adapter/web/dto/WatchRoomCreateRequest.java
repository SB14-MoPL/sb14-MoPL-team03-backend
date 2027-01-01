package com.sprint.mopl.watch.adapter.web.dto;

import com.sprint.mopl.watch.application.command.CreateWatchRoomCommand;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

public record WatchRoomCreateRequest(
        @NotNull(message = "작품을 선택해 주세요.") UUID contentId,

        @Pattern(regexp = "(?s)(?=.*\\S).{1,100}", message = "제목은 공백만 쓸 수 없고 100자까지 쓸 수 있습니다.")
        String title,

        @NotNull(message = "연결 ID가 필요합니다.") UUID connectionId) {

    public CreateWatchRoomCommand toCommand(UUID hostId) {
        return new CreateWatchRoomCommand(hostId, contentId, title, connectionId);
    }
}
