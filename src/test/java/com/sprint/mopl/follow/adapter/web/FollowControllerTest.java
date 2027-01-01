package com.sprint.mopl.follow.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class FollowControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    private UUID woody;
    private UUID buzz;

    @BeforeEach
    void setUp() {
        woody = saveUser("woody@example.com", "우디");
        buzz = saveUser("buzz@example.com", "버즈");
    }

    @Test
    @DisplayName("팔로우하면 수와 내 관계에 보이고, 받은 id로 취소하면 관계가 null이 된다")
    void followThenUnfollow() throws Exception {
        String created = follow("{\"followeeId\":\"%s\"}".formatted(buzz))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Map<String, Object> follow = JsonPath.read(created, "$");
        assertThat(follow)
                .containsOnlyKeys("id", "followerId", "followeeId")
                .containsEntry("followerId", woody.toString())
                .containsEntry("followeeId", buzz.toString());

        expectBody("/api/follows/count?followeeId=" + buzz, "1");
        expectBody("/api/follows/following-count?followerId=" + woody, "1");
        expectBody("/api/follows/followed-by-me?followeeId=" + buzz, created);

        mockMvc.perform(delete("/api/follows/" + follow.get("id")).with(csrf()).header("X-User-Id", woody))
                .andExpect(status().isNoContent());

        expectBody("/api/follows/followed-by-me?followeeId=" + buzz, "null");
        expectBody("/api/follows/count?followeeId=" + buzz, "0");
    }

    @Test
    @DisplayName("팔로우할 회원이 빠지면 400이다")
    void rejectMissingFollowee() throws Exception {
        follow("{}").andExpect(status().isBadRequest());
    }

    private ResultActions follow(String body) throws Exception {
        return mockMvc.perform(post("/api/follows")
                .with(csrf())
                .header("X-User-Id", woody)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private void expectBody(String url, String body) throws Exception {
        mockMvc.perform(get(url).header("X-User-Id", woody))
                .andExpect(status().isOk())
                .andExpect(content().string(body));
    }

    private UUID saveUser(String email, String name) {
        return userRepository.saveAndFlush(User.create(email, name, "hash")).getId();
    }
}
