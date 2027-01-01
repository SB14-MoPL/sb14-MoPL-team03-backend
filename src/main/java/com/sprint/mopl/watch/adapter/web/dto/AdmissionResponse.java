package com.sprint.mopl.watch.adapter.web.dto;

import java.util.UUID;

public record AdmissionResponse(UUID membershipId, boolean resumed, RoomStateResponse snapshot) {}
