package com.sprint.mopl.notification.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sprint.mopl.notification.domain.Notification;
import com.sprint.mopl.notification.domain.NotificationKind;
import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.support.IntegrationTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class NotificationControllerTest {

    private static final String LIST_URL = "/api/notifications?limit=20&sortDirection=DESCENDING&sortBy=createdAt";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    NotificationRepository notificationRepository;

    private final UUID userId = UUID.randomUUID();

    @Test
    @DisplayName("목록을 API 명세의 필드로 주고, 받은 readThrough로 모두 읽음 처리한다")
    void getNotificationsThenReadAll() throws Exception {
        notificationRepository.saveAndFlush(Notification.create(
                userId, UUID.randomUUID(), NotificationKind.FOLLOW, "새 팔로우", "우디님이 팔로우했습니다.", null));

        String body = mockMvc.perform(get(LIST_URL).header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1))
                .andExpect(jsonPath("$.data[0].content").value("우디님이 팔로우했습니다."))
                .andExpect(jsonPath("$.data[0].isRead").value(false))
                .andExpect(jsonPath("$.data[0].level").value("INFO"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Map<String, Object> response = JsonPath.read(body, "$");
        Map<String, Object> notification = JsonPath.read(body, "$.data[0]");
        assertThat(response)
                .containsOnlyKeys(
                        "data",
                        "nextCursor",
                        "nextIdAfter",
                        "hasNext",
                        "totalCount",
                        "sortBy",
                        "sortDirection",
                        "unreadCount",
                        "readThrough");
        assertThat(notification)
                .containsOnlyKeys(
                        "id",
                        "receiverId",
                        "eventId",
                        "kind",
                        "title",
                        "content",
                        "conversationId",
                        "createdAt",
                        "updatedAt",
                        "readAt",
                        "isRead",
                        "level");

        mockMvc.perform(post("/api/notifications/read-all")
                        .with(csrf())
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"readThrough\":\"%s\"}".formatted(response.get("readThrough"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }
}
