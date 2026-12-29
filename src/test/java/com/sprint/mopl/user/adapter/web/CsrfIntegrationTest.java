package com.sprint.mopl.user.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mopl.support.IntegrationTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

// csrf()를 쓰는 다른 테스트와 섞이지 않게 따로 띄움
@TestPropertySource(properties = "test.context=csrf")
@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class CsrfIntegrationTest {

    private static final String COOKIE_NAME = "XSRF-TOKEN";
    private static final String HEADER_NAME = "X-XSRF-TOKEN";

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("토큰을 요청하면 화면에서 읽을 수 있는 쿠키를 준다")
    void getCsrfToken() throws Exception {
        mockMvc.perform(get("/api/auth/csrf-token"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().exists(COOKIE_NAME))
                .andExpect(cookie().httpOnly(COOKIE_NAME, false))
                .andExpect(cookie().path(COOKIE_NAME, "/"))
                .andExpect(cookie().sameSite(COOKIE_NAME, "Lax"));
    }

    @Test
    @DisplayName("받은 토큰을 헤더에 넣으면 가입된다")
    void signUpWithToken() throws Exception {
        Cookie token = issueToken();

        mockMvc.perform(signUp().cookie(token).header(HEADER_NAME, token.getValue()))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("헤더가 없으면 403과 공통 에러 응답을 준다")
    void signUpWithoutHeader() throws Exception {
        mockMvc.perform(signUp().cookie(issueToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.exceptionName").isNotEmpty())
                .andExpect(jsonPath("$.message").value("접근 권한이 없습니다."));
    }

    @Test
    @DisplayName("헤더 값이 쿠키와 다르면 403")
    void signUpWithWrongHeader() throws Exception {
        mockMvc.perform(signUp().cookie(issueToken()).header(HEADER_NAME, "wrong"))
                .andExpect(status().isForbidden());
    }

    private Cookie issueToken() throws Exception {
        Cookie token = mockMvc.perform(get("/api/auth/csrf-token"))
                .andReturn()
                .getResponse()
                .getCookie(COOKIE_NAME);
        assertThat(token).isNotNull();
        return token;
    }

    private MockHttpServletRequestBuilder signUp() {
        return post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": "모플", "email": "test@example.com", "password": "password1"}
                """);
    }
}
