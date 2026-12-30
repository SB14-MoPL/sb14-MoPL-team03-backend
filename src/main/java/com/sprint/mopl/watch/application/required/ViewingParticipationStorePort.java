package com.sprint.mopl.watch.application.required;

import com.sprint.mopl.watch.domain.ViewingParticipation;

public interface ViewingParticipationStorePort {

    boolean enter(ViewingParticipation participation);

    void cancelEntry(ViewingParticipation participation);
}
