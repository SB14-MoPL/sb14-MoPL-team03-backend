package com.sprint.mopl.watch.application.required;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.watch.domain.CloseReason;
import com.sprint.mopl.watch.domain.WatchRoom;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class WatchRoomRepositoryTest {

    private static final Instant CLOSED_AT = Instant.parse("2027-01-05T11:00:00.123456Z");

    @Autowired
    WatchRoomRepository watchRoomRepository;

    @Autowired
    EntityManager entityManager;

    @ParameterizedTest
    @EnumSource(CloseReason.class)
    @DisplayName("방을 끝내면 종료 시각과 사유가 저장된다")
    void savesClosedRoom(CloseReason reason) {
        WatchRoom room = watchRoomRepository.saveAndFlush(WatchRoom.create(UUID.randomUUID(), UUID.randomUUID(), null));

        room.close(reason, CLOSED_AT);
        entityManager.flush();
        entityManager.clear();

        WatchRoom saved = watchRoomRepository.findById(room.getId()).orElseThrow();
        assertThat(saved.isClosed()).isTrue();
        assertThat(saved.getCloseReason()).isEqualTo(reason);
        assertThat(saved.getClosedAt()).isEqualTo(CLOSED_AT);
        assertThat(saved.getTitle()).isNull();
    }
}
