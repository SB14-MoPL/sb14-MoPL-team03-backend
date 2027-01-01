package com.sprint.mopl.watch.adapter.web;

import com.sprint.mopl.global.web.LoginUserId;
import com.sprint.mopl.watch.adapter.web.dto.AdmissionResponse;
import com.sprint.mopl.watch.adapter.web.dto.RoomStateResponse;
import com.sprint.mopl.watch.adapter.web.dto.WatchRoomCreateRequest;
import com.sprint.mopl.watch.adapter.web.dto.WatchRoomEnterRequest;
import com.sprint.mopl.watch.application.WatchRoomApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "시청룸")
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class WatchRoomController {

    private final WatchRoomApplicationService watchRoomApplicationService;

    @Operation(summary = "시청룸 개설과 자동 입장")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdmissionResponse create(@LoginUserId UUID userId, @RequestBody @Valid WatchRoomCreateRequest request) {
        return AdmissionResponse.from(watchRoomApplicationService.create(request.toCommand(userId)));
    }

    @Operation(summary = "시청룸 입장")
    @PostMapping("/{roomId}/members")
    public AdmissionResponse enter(
            @LoginUserId UUID userId, @PathVariable UUID roomId, @RequestBody @Valid WatchRoomEnterRequest request) {
        throw new UnsupportedOperationException();
    }

    @Operation(summary = "방 상태와 참여자 조회")
    @GetMapping("/{roomId}")
    public RoomStateResponse getState(@LoginUserId UUID userId, @PathVariable UUID roomId) {
        return RoomStateResponse.from(watchRoomApplicationService.getState(roomId, userId));
    }
}
