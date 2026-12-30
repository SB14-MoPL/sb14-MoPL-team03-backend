package com.sprint.mopl.watch.adapter.infra;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.watch.domain.ParticipationRole;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class RedisViewingParticipationStoreTest {

    private static final Instant JOINED_AT = Instant.parse("2026-12-30T10:00:00Z");

    @Autowired
    RedisViewingParticipationStore store;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    JsonMapper jsonMapper;

    private final UUID userId = UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        redisTemplate.delete(RedisKeys.presence(userId));
    }

    @Test
    @DisplayName("참여 중인 방이 없으면 입장하고 참여 정보를 그대로 저장한다")
    void entersWhenNotParticipating() {
        ViewingParticipation participation = participationIn(UUID.randomUUID());

        boolean entered = store.enter(participation);

        assertThat(entered).isTrue();
        assertThat(savedParticipation()).isEqualTo(participation);
    }

    @Test
    @DisplayName("이미 다른 방에 참여 중이면 거절하고 처음 참여 정보를 유지한다")
    void rejectsWhenParticipatingInAnotherRoom() {
        ViewingParticipation first = participationIn(UUID.randomUUID());
        store.enter(first);

        boolean entered = store.enter(participationIn(UUID.randomUUID()));

        assertThat(entered).isFalse();
        assertThat(savedParticipation()).isEqualTo(first);
    }

    @Test
    @DisplayName("같은 방을 새 창에서 열어도 거절한다")
    void rejectsSameRoomFromAnotherWindow() {
        UUID roomId = UUID.randomUUID();
        ViewingParticipation first = participationIn(roomId);
        store.enter(first);

        boolean entered = store.enter(participationIn(roomId));

        assertThat(entered).isFalse();
        assertThat(savedParticipation()).isEqualTo(first);
    }

    private ViewingParticipation participationIn(UUID roomId) {
        return ViewingParticipation.create(userId, roomId, UUID.randomUUID(), ParticipationRole.VIEWER, JOINED_AT);
    }

    private ViewingParticipation savedParticipation() {
        String value = redisTemplate.opsForValue().get(RedisKeys.presence(userId));
        return jsonMapper.readValue(value, ViewingParticipation.class);
    }
}
