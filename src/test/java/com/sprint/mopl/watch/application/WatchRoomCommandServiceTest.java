package com.sprint.mopl.watch.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.watch.application.command.CreateWatchRoomCommand;
import com.sprint.mopl.watch.application.dto.CreateWatchRoomResult;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.application.required.WatchRoomRepository;
import com.sprint.mopl.watch.domain.ParticipationRole;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import com.sprint.mopl.watch.domain.WatchRoom;
import java.sql.SQLException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class WatchRoomCommandServiceTest {

    @Autowired
    WatchRoomCommandService service;

    @Autowired
    WatchRoomRepository watchRoomRepository;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    TransactionTemplate transactionTemplate;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    Clock clock;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    DataSource dataSource;

    private final UUID hostId = UUID.randomUUID();
    private final UUID connectionId = UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        List<WatchRoom> rooms = savedRooms();
        redisTemplate.delete(RedisKeys.presence(hostId));
        rooms.forEach(room -> redisTemplate.delete(RedisKeys.members(room.getId())));
        watchRoomRepository.deleteAll(rooms);
    }

    @Test
    @DisplayName("방을 만들면 열린 방이 저장되고 방장이 입장한다")
    void createsRoomAndEntersHost() {
        CreateWatchRoomResult result = service.create(command());
        WatchRoom room = result.room();

        assertThat(savedRooms()).singleElement().satisfies(saved -> {
            assertThat(saved.getId()).isEqualTo(room.getId());
            assertThat(saved.isClosed()).isFalse();
        });
        ViewingParticipation participation = savedParticipation();
        assertThat(participation).isEqualTo(result.participation());
        assertThat(participation.roomId()).isEqualTo(room.getId());
        assertThat(participation.connectionId()).isEqualTo(connectionId);
        assertThat(participation.role()).isEqualTo(ParticipationRole.HOST);
        assertThat(redisTemplate.opsForHash().keys(RedisKeys.members(room.getId())))
                .containsExactly(hostId.toString());
    }

    @Test
    @DisplayName("이미 참여 중이면 거절하고 새 방과 기존 참여를 건드리지 않는다")
    void rejectsWhenAlreadyParticipating() {
        WatchRoom first = service.create(command()).room();

        assertThatThrownBy(() -> service.create(command()))
                .isInstanceOfSatisfying(
                        MoplException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(WatchErrorCode.ALREADY_PARTICIPATING));

        assertThat(savedRooms()).extracting(WatchRoom::getId).containsExactly(first.getId());
        assertThat(savedParticipation().roomId()).isEqualTo(first.getId());
    }

    @Test
    @DisplayName("참여를 저장할 수 없으면 방이 남지 않는다")
    void leavesNoRoomWhenParticipationIsUnavailable() {
        var brokenService = new WatchRoomCommandService(watchRoomRepository, new UnavailableStore(), clock);

        assertThatThrownBy(() -> transactionTemplate.execute(status -> brokenService.create(command())))
                .isInstanceOfSatisfying(
                        MoplException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(WatchErrorCode.PARTICIPATION_UNAVAILABLE));

        assertThat(savedRooms()).isEmpty();
    }

    @Test
    @DisplayName("입장한 뒤 방 저장이 취소되면 입장도 취소한다")
    void cancelsEntryWhenTransactionRollsBack() {
        UUID roomId = transactionTemplate.execute(status -> {
            CreateWatchRoomResult result = service.create(command());
            status.setRollbackOnly();
            return result.room().getId();
        });

        assertThat(savedRooms()).isEmpty();
        assertThat(redisTemplate.hasKey(RedisKeys.presence(hostId))).isFalse();
        assertThat(redisTemplate.hasKey(RedisKeys.members(roomId))).isFalse();
    }

    @Test
    @DisplayName("확정하는 순간 MySQL 연결이 끊겨도 입장을 취소한다")
    void cancelsEntryWhenCommitFails() {
        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
                    service.create(command());
                    killCurrentConnection();
                }))
                .isInstanceOf(RuntimeException.class);

        assertThat(savedRooms()).isEmpty();
        assertThat(redisTemplate.hasKey(RedisKeys.presence(hostId))).isFalse();
    }

    private void killCurrentConnection() {
        Long id = jdbcTemplate.queryForObject("SELECT CONNECTION_ID()", Long.class);
        try (var connection = dataSource.getConnection();
                var statement = connection.createStatement()) {
            statement.execute("KILL " + id);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private CreateWatchRoomCommand command() {
        return new CreateWatchRoomCommand(hostId, UUID.randomUUID(), "토이 스토리 같이 봐요", connectionId);
    }

    private List<WatchRoom> savedRooms() {
        return watchRoomRepository.findAll().stream()
                .filter(room -> room.getHostId().equals(hostId))
                .toList();
    }

    private ViewingParticipation savedParticipation() {
        String value = redisTemplate.opsForValue().get(RedisKeys.presence(hostId));
        return jsonMapper.readValue(value, ViewingParticipation.class);
    }

    private static class UnavailableStore implements ViewingParticipationStorePort {

        @Override
        public boolean enter(ViewingParticipation participation) {
            throw new MoplException(WatchErrorCode.PARTICIPATION_UNAVAILABLE);
        }

        @Override
        public void cancelEntry(ViewingParticipation participation) {}

        @Override
        public List<ViewingParticipation> findMembers(UUID roomId) {
            return List.of();
        }
    }
}
