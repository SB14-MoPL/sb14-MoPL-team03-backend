package com.sprint.mopl.watch.adapter.infra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.watch.domain.ParticipationRole;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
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
    private final Set<UUID> roomIds = ConcurrentHashMap.newKeySet();

    @AfterEach
    void cleanUp() {
        redisTemplate.delete(RedisKeys.presence(userId));
        roomIds.forEach(roomId -> redisTemplate.delete(RedisKeys.members(roomId)));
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
    @DisplayName("입장하면 방의 참여자 명단에도 참여 정보를 저장한다")
    void addsToRoomMembers() {
        ViewingParticipation participation = participationIn(UUID.randomUUID());

        store.enter(participation);

        assertThat(savedMember(participation)).isEqualTo(participation);
    }

    @Test
    @DisplayName("입장을 거절당한 방의 참여자 명단에는 들어가지 않는다")
    void doesNotAddToMembersWhenRejected() {
        ViewingParticipation rejected = participationIn(UUID.randomUUID());
        store.enter(participationIn(UUID.randomUUID()));

        store.enter(rejected);

        assertThat(redisTemplate.hasKey(RedisKeys.members(rejected.roomId()))).isFalse();
    }

    @Test
    @DisplayName("참여자 명단에 저장하지 못하면 503으로 거절하고 참여 정보도 남기지 않는다")
    void leavesNothingWhenMemberIsNotSaved() {
        ViewingParticipation participation = participationIn(UUID.randomUUID());
        redisTemplate.opsForValue().set(RedisKeys.members(participation.roomId()), "Hash가 아닌 값");

        assertThatThrownBy(() -> store.enter(participation))
                .isInstanceOfSatisfying(
                        MoplException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(WatchErrorCode.PARTICIPATION_UNAVAILABLE));

        assertThat(redisTemplate.hasKey(RedisKeys.presence(userId))).isFalse();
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

    @Test
    @DisplayName("두 방에 동시에 입장하면 하나만 성공한다")
    void onlyOneEntersConcurrently() throws Exception {
        ViewingParticipation roomA = participationIn(UUID.randomUUID());
        ViewingParticipation roomB = participationIn(UUID.randomUUID());
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> enteredA = executor.submit(() -> {
                start.await();
                return store.enter(roomA);
            });
            Future<Boolean> enteredB = executor.submit(() -> {
                start.await();
                return store.enter(roomB);
            });

            start.countDown();

            Boolean a = enteredA.get();
            Boolean b = enteredB.get();

            assertThat(a).isNotEqualTo(b);
        }
    }

    @Test
    @DisplayName("입장을 취소하면 다시 입장할 수 있다")
    void entersAgainAfterCancel() {
        ViewingParticipation first = participationIn(UUID.randomUUID());
        store.enter(first);

        store.cancelEntry(first);

        assertThat(store.enter(participationIn(UUID.randomUUID()))).isTrue();
    }

    @Test
    @DisplayName("입장을 취소하면 참여자 명단에서 그 회원만 빠진다")
    void removesOnlyCanceledMember() {
        UUID roomId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        ViewingParticipation canceled = participationIn(roomId);
        ViewingParticipation other =
                ViewingParticipation.create(otherUserId, roomId, UUID.randomUUID(), ParticipationRole.HOST, JOINED_AT);
        store.enter(canceled);
        store.enter(other);
        try {
            store.cancelEntry(canceled);

            assertThat(redisTemplate.opsForHash().keys(RedisKeys.members(roomId)))
                    .containsExactly(otherUserId.toString());
        } finally {
            redisTemplate.delete(RedisKeys.presence(otherUserId));
        }
    }

    @Test
    @DisplayName("방의 참여자를 먼저 입장한 순서대로 꺼낸다")
    void findsMembersInJoinedOrder() {
        UUID roomId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        ViewingParticipation late = participationIn(roomId);
        ViewingParticipation early = ViewingParticipation.create(
                otherUserId, roomId, UUID.randomUUID(), ParticipationRole.HOST, JOINED_AT.minusSeconds(60));
        store.enter(late);
        store.enter(early);
        try {
            assertThat(store.findMembers(roomId)).containsExactly(early, late);
        } finally {
            redisTemplate.delete(RedisKeys.presence(otherUserId));
        }
    }

    @Test
    @DisplayName("참여자가 없는 방은 빈 목록을 준다")
    void findsNoMembers() {
        assertThat(store.findMembers(UUID.randomUUID())).isEmpty();
    }

    @Test
    @DisplayName("Redis에 연결할 수 없으면 503으로 거절한다")
    void rejectsWhenRedisIsDown() {
        LettuceConnectionFactory unreachable = new LettuceConnectionFactory("localhost", 1);
        unreachable.afterPropertiesSet();
        unreachable.start();
        try {
            var brokenStore = new RedisViewingParticipationStore(new StringRedisTemplate(unreachable), jsonMapper);

            assertThatThrownBy(() -> brokenStore.enter(participationIn(UUID.randomUUID())))
                    .isInstanceOfSatisfying(MoplException.class, e -> {
                        assertThat(e.getErrorCode()).isEqualTo(WatchErrorCode.PARTICIPATION_UNAVAILABLE);
                        assertThat(e.getErrorCode().getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    });
        } finally {
            unreachable.destroy();
        }
    }

    private ViewingParticipation participationIn(UUID roomId) {
        roomIds.add(roomId);
        return ViewingParticipation.create(userId, roomId, UUID.randomUUID(), ParticipationRole.VIEWER, JOINED_AT);
    }

    private ViewingParticipation savedMember(ViewingParticipation participation) {
        Object value = redisTemplate
                .opsForHash()
                .get(
                        RedisKeys.members(participation.roomId()),
                        participation.userId().toString());
        return jsonMapper.readValue((String) value, ViewingParticipation.class);
    }

    private ViewingParticipation savedParticipation() {
        String value = redisTemplate.opsForValue().get(RedisKeys.presence(userId));
        return jsonMapper.readValue(value, ViewingParticipation.class);
    }
}
