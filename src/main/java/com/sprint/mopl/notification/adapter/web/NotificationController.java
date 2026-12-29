package com.sprint.mopl.notification.adapter.web;

import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.web.LoginUserId;
import com.sprint.mopl.notification.adapter.web.dto.NotificationListResponse;
import com.sprint.mopl.notification.adapter.web.dto.NotificationReadAllRequest;
import com.sprint.mopl.notification.adapter.web.dto.NotificationSortRequest;
import com.sprint.mopl.notification.adapter.web.dto.UnreadCountResponse;
import com.sprint.mopl.notification.application.NotificationCommandService;
import com.sprint.mopl.notification.application.NotificationQueryService;
import com.sprint.mopl.notification.application.dto.NotificationPageView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "알림")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationQueryService notificationQueryService;
    private final NotificationCommandService notificationCommandService;

    @Operation(summary = "알림 목록과 미읽음 개수")
    @GetMapping
    public NotificationListResponse getNotifications(
            @LoginUserId UUID userId,
            @ParameterObject @Valid CursorRequest request,
            @ParameterObject @Valid NotificationSortRequest sort) {
        NotificationPageView notifications = notificationQueryService.getNotifications(userId, request);
        return NotificationListResponse.from(notifications);
    }

    @Operation(summary = "조회 시점까지 모두 읽음")
    @PostMapping("/read-all")
    public UnreadCountResponse readAll(
            @LoginUserId UUID userId, @RequestBody @Valid NotificationReadAllRequest request) {
        long unreadCount = notificationCommandService.readAll(userId, request.readThrough());
        return new UnreadCountResponse(unreadCount);
    }
}
