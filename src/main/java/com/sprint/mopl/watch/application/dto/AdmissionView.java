package com.sprint.mopl.watch.application.dto;

import java.util.UUID;

public record AdmissionView(UUID participationId, RoomStateView state) {}
