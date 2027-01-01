package com.sprint.mopl.watch.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.api.port.UserQueryPort;
import com.sprint.mopl.watch.application.command.CreateWatchRoomCommand;
import com.sprint.mopl.watch.application.required.WatchRoomRepository;
import com.sprint.mopl.watch.domain.WatchRoom;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@IntegrationTest
class WatchRoomApplicationServiceTest {

    @Autowired
    WatchRoomApplicationService service;

    @Autowired
    WatchRoomRepository watchRoomRepository;

    @Autowired
    StringRedisTemplate redisTemplate;

    @MockitoSpyBean
    UserQueryPort userQueryPort;

    private final UUID hostId = UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        List<WatchRoom> rooms = savedRooms();
        redisTemplate.delete(RedisKeys.presence(hostId));
        rooms.forEach(room -> redisTemplate.delete(RedisKeys.members(room.getId())));
        watchRoomRepository.deleteAll(rooms);
    }

    @Test
    @DisplayName("방을 만든 뒤 응답을 채우지 못하면 방과 입장이 모두 취소된다")
    void cancelsRoomWhenStateCannotBeLoaded() {
        willThrow(new IllegalStateException("회원 조회 실패")).given(userQueryPort).findSummaries(any());

        assertThatThrownBy(() -> service.create(
                        new CreateWatchRoomCommand(hostId, UUID.randomUUID(), "토이 스토리 같이 봐요", UUID.randomUUID())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("회원 조회 실패");

        assertThat(savedRooms()).isEmpty();
        assertThat(redisTemplate.hasKey(RedisKeys.presence(hostId))).isFalse();
    }

    private List<WatchRoom> savedRooms() {
        return watchRoomRepository.findAll().stream()
                .filter(room -> room.getHostId().equals(hostId))
                .toList();
    }
}
