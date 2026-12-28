package com.sprint.mopl.global.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mopl.support.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@AutoConfigureMockMvc
class SpaRoutingIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("루트 경로(/)는 index.html로 포워드되고 /index.html은 새 프론트엔드 화면을 반환한다")
    void rootAndIndexHtmlReturnFrontend() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<div id=\"root\"></div>")));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "/sign-in",
                "/sign-up",
                "/reset-password",
                "/change-password",
                "/contents",
                "/contents/123",
                "/playlists",
                "/playlists/456",
                "/rooms/789",
                "/profiles/user-1",
                "/conversations",
                "/conversations/conv-1",
                "/admin/users",
                "/not-found/nested"
            })
    @DisplayName("프론트엔드 화면 주소(중첩 주소 포함)는 index.html을 200으로 반환한다")
    void frontendRoutesReturnIndexHtml(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<div id=\"root\"></div>")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/nonexistent", "/ws/nonexistent", "/assets/none.js"})
    @DisplayName("없는 API·WebSocket 주소와 확장자가 있는 없는 정적 파일은 404를 반환한다")
    void missingApiWsAndStaticFilesReturn404(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET이 아닌 화면 주소 요청에는 index.html을 반환하지 않는다")
    void nonGetRequestDoesNotReturnIndexHtml() throws Exception {
        mockMvc.perform(post("/contents").with(csrf())).andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("Actuator health와 Swagger UI, OpenAPI 문서는 정상 동작을 유지한다")
    void actuatorHealthAndSwaggerArePreserved() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
