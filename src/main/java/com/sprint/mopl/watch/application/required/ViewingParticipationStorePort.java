package com.sprint.mopl.watch.application.required;

import com.sprint.mopl.watch.domain.ViewingParticipation;
import java.util.List;
import java.util.UUID;

public interface ViewingParticipationStorePort {

    boolean enter(ViewingParticipation participation);

    void cancelEntry(ViewingParticipation participation);

    List<ViewingParticipation> findMembers(UUID roomId);
}
