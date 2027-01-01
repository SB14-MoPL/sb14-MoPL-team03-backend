package com.sprint.mopl.watch.adapter.web.dto;

import com.sprint.mopl.watch.application.dto.AdmissionView;
import java.util.UUID;

public record AdmissionResponse(UUID membershipId, boolean resumed, RoomStateResponse snapshot) {

    public static AdmissionResponse from(AdmissionView admission) {
        return new AdmissionResponse(admission.participationId(), false, RoomStateResponse.from(admission.state()));
    }
}
