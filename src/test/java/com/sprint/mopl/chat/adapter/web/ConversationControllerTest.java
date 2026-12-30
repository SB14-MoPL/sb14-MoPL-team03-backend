package com.sprint.mopl.chat.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sprint.mopl.chat.domain.Conversation;
import com.sprint.mopl.chat.domain.DirectMessage;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class ConversationControllerTest {

    private static final String LIST_URL = "/api/conversations?limit=10&sortDirection=DESCENDING&sortBy=createdAt";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager entityManager;

    private UUID woody;
    private UUID buzz;
    private UUID jessie;
    private UUID conversationId;

    @BeforeEach
    void setUp() {
        woody = saveUser("우디");
        buzz = saveUser("버즈");
        jessie = saveUser("제시");
        conversationId = startConversation(woody, buzz);
    }

    @Test
    @DisplayName("상세는 API 명세의 필드로 주고, 상대로 찾은 결과와 같다")
    void getConversation() throws Exception {
        String body = getAs(buzz, "/api/conversations/" + conversationId)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Map<String, Object> conversation = JsonPath.read(body, "$");
        assertThat(conversation)
                .containsOnlyKeys("id", "with", "lastestMessage", "hasUnread", "lastReadMessageId")
                .containsEntry("id", conversationId.toString())
                .containsEntry("hasUnread", true)
                .containsEntry("lastReadMessageId", null);
        assertThat(JsonPath.<Map<String, Object>>read(body, "$.with"))
                .containsOnlyKeys("userId", "name", "profileImageUrl")
                .containsEntry("userId", woody.toString());
        assertThat(JsonPath.<Map<String, Object>>read(body, "$.lastestMessage"))
                .containsOnlyKeys("id", "conversationId", "sender", "receiver", "content", "createdAt")
                .containsEntry("content", "안녕");
        assertThat(JsonPath.<String>read(body, "$.lastestMessage.sender.name")).isEqualTo("우디");
        assertThat(JsonPath.<String>read(body, "$.lastestMessage.receiver.name"))
                .isEqualTo("버즈");

        getAs(buzz, "/api/conversations/with?userId=" + woody)
                .andExpect(status().isOk())
                .andExpect(content().string(body));
    }

    @Test
    @DisplayName("목록은 내 대화방만 상대 이름으로 찾아 준다")
    void getConversations() throws Exception {
        startConversation(jessie, woody);

        getAs(woody, LIST_URL)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.totalCount").value(2))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.sortBy").value("createdAt"));
        getAs(woody, LIST_URL + "&keywordLike=버즈")
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].with.name").value("버즈"));
    }

    @Test
    @DisplayName("대화한 적 없는 상대를 확인하면 본문이 null이다")
    void findNoConversation() throws Exception {
        getAs(buzz, "/api/conversations/with?userId=" + jessie)
                .andExpect(status().isOk())
                .andExpect(content().string("null"));
    }

    @Test
    @DisplayName("내가 들어 있지 않은 대화방은 404, 잘못된 검색 조건은 400이다")
    void rejectRequest() throws Exception {
        getAs(jessie, "/api/conversations/" + conversationId).andExpect(status().isNotFound());
        getAs(woody, LIST_URL + "&keywordLike=" + "가".repeat(51)).andExpect(status().isBadRequest());
        getAs(woody, LIST_URL.replace("createdAt", "name")).andExpect(status().isBadRequest());
    }

    private ResultActions getAs(UUID userId, String url) throws Exception {
        return mockMvc.perform(get(url).header("X-User-Id", userId));
    }

    private UUID saveUser(String name) {
        User user = User.create(UUID.randomUUID() + "@example.com", name, null);
        entityManager.persist(user);
        return user.getId();
    }

    private UUID startConversation(UUID senderId, UUID receiverId) {
        Conversation conversation = Conversation.create(senderId, receiverId);
        conversation.updateLastMessageAt(Instant.now());
        entityManager.persist(conversation);
        entityManager.persist(DirectMessage.create(conversation.getId(), senderId, "안녕"));
        entityManager.flush();
        return conversation.getId();
    }
}
