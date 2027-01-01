package com.sprint.mopl.watch.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.application.required.WatchRoomRepository;
import com.sprint.mopl.watch.domain.CloseReason;
import com.sprint.mopl.watch.domain.ParticipationRole;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import com.sprint.mopl.watch.domain.WatchRoom;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class WatchRoomControllerTest {

    private static final Instant JOINED_AT = Instant.parse("2027-01-01T09:00:00Z");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    WatchRoomRepository watchRoomRepository;

    @Autowired
    ViewingParticipationStorePort participationStore;

    @Autowired
    StringRedisTemplate redisTemplate;

    private UUID woody;
    private UUID buzz;
    private WatchRoom room;

    @BeforeEach
    void setUp() {
        woody = saveUser("woody@example.com", "우디");
        buzz = saveUser("buzz@example.com", "버즈");
        room = watchRoomRepository.saveAndFlush(WatchRoom.create(UUID.randomUUID(), woody, "토이 스토리 같이 봐요"));
        enter(woody, ParticipationRole.HOST, JOINED_AT);
    }

    @AfterEach
    void cleanUp() {
        redisTemplate.delete(
                List.of(RedisKeys.presence(woody), RedisKeys.presence(buzz), RedisKeys.members(room.getId())));
    }

    @Test
    @DisplayName("참여자가 조회하면 방 정보와 입장한 순서대로 참여자의 이름을 준다")
    void showsRoomState() throws Exception {
        enter(buzz, ParticipationRole.VIEWER, JOINED_AT.plusSeconds(60));

        getState(buzz, room.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.room.id").value(room.getId().toString()))
                .andExpect(jsonPath("$.room.title").value("토이 스토리 같이 봐요"))
                .andExpect(jsonPath("$.room.host.name").value("우디"))
                .andExpect(jsonPath("$.room.participantCount").value(2))
                .andExpect(jsonPath("$.members[0].user.name").value("우디"))
                .andExpect(jsonPath("$.members[0].role").value("HOST"))
                .andExpect(jsonPath("$.members[1].user.name").value("버즈"))
                .andExpect(jsonPath("$.members[1].role").value("VIEWER"))
                .andExpect(jsonPath("$.queue").isEmpty())
                .andExpect(jsonPath("$.playback.state").value("EMPTY"));
    }

    @Test
    @DisplayName("값이 없어도 명세의 필드를 빠뜨리지 않는다")
    void keepsAllFields() throws Exception {
        String body = getState(woody, room.getId()).andReturn().getResponse().getContentAsString();

        assertKeys(body, "$", "room", "members", "queue", "playback", "version", "returnDeadline");
        assertKeys(
                body,
                "$.room",
                "id",
                "contentId",
                "contentTitle",
                "thumbnailUrl",
                "title",
                "displayTitle",
                "host",
                "createdAt",
                "participantCount",
                "hostWaiting");
        assertKeys(body, "$.members[0]", "user", "role", "state", "joinedAt");
        assertKeys(body, "$.members[0].user", "userId", "name", "profileImageUrl");
        assertKeys(body, "$.playback", "itemId", "state", "positionMs", "changedAt", "serverTime");
    }

    @Test
    @DisplayName("참여자가 아니면 403이다")
    void rejectsNonMember() throws Exception {
        getState(buzz, room.getId())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(WatchErrorCode.NOT_MEMBER.getMessage()));
    }

    @Test
    @DisplayName("끝난 방은 410이다")
    void rejectsClosedRoom() throws Exception {
        room.close(CloseReason.values()[0], Instant.now());
        watchRoomRepository.saveAndFlush(room);

        getState(woody, room.getId())
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message").value(WatchErrorCode.ROOM_CLOSED.getMessage()));
    }

    @Test
    @DisplayName("없는 방은 404다")
    void rejectsMissingRoom() throws Exception {
        getState(woody, UUID.randomUUID())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(WatchErrorCode.ROOM_NOT_FOUND.getMessage()));
    }

    @Test
    @DisplayName("방을 만들면 201이고 방장이 입장한 상태를 준다")
    void createsRoom() throws Exception {
        createRoom(buzz, "버즈와 같이 봐요")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.membershipId").isNotEmpty())
                .andExpect(jsonPath("$.resumed").value(false))
                .andExpect(jsonPath("$.snapshot.room.title").value("버즈와 같이 봐요"))
                .andExpect(jsonPath("$.snapshot.room.host.name").value("버즈"))
                .andExpect(jsonPath("$.snapshot.members.length()").value(1))
                .andExpect(jsonPath("$.snapshot.members[0].user.name").value("버즈"))
                .andExpect(jsonPath("$.snapshot.members[0].role").value("HOST"));
    }

    @Test
    @DisplayName("이미 참여 중이면 방을 만들 수 없고 409다")
    void rejectsCreateWhenParticipating() throws Exception {
        createRoom(woody, "두 번째 방")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(WatchErrorCode.ALREADY_PARTICIPATING.getMessage()));
    }

    @Test
    @DisplayName("제목은 100자까지 되고 101자는 400이다")
    void limitsTitleLength() throws Exception {
        createRoom(buzz, "가".repeat(101)).andExpect(status().isBadRequest());
        createRoom(buzz, "가".repeat(100)).andExpect(status().isCreated());
    }

    private ResultActions createRoom(UUID userId, String title) throws Exception {
        String body = """
                {"contentId": "%s", "title": "%s", "connectionId": "%s"}
                """.formatted(UUID.randomUUID(), title, UUID.randomUUID());
        return mockMvc.perform(post("/api/rooms")
                .with(csrf())
                .header("X-User-Id", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions getState(UUID userId, UUID roomId) throws Exception {
        return mockMvc.perform(get("/api/rooms/" + roomId).header("X-User-Id", userId));
    }

    private void enter(UUID userId, ParticipationRole role, Instant joinedAt) {
        participationStore.enter(ViewingParticipation.create(userId, room.getId(), UUID.randomUUID(), role, joinedAt));
    }

    private UUID saveUser(String email, String name) {
        return userRepository.saveAndFlush(User.create(email, name, "hash")).getId();
    }

    private void assertKeys(String body, String path, String... keys) {
        Map<String, Object> value = JsonPath.read(body, path);
        assertThat(value).containsOnlyKeys(keys);
    }
}
