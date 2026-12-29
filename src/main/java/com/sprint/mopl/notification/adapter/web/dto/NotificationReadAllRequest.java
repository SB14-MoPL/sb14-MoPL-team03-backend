package com.sprint.mopl.notification.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;

/** @param readThrough 알림 목록에서 받은 읽음 기준. 받은 값을 그대로 보낸다. */
public record NotificationReadAllRequest(@NotBlank String readThrough) {}
