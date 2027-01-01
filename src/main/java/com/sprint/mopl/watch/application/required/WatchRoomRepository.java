package com.sprint.mopl.watch.application.required;

import com.sprint.mopl.watch.domain.WatchRoom;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchRoomRepository extends JpaRepository<WatchRoom, UUID> {}
