package com.sprint.mopl.user.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mopl.support.IntegrationTest;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class UserControllerIntegrationTest {

    private static final String EMAIL = "test@example.com";
    private static final String NAME = "모플";
    private static final String PASSWORD = "password1";

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("가입하면 201과 회원 정보를 돌려주고 응답과 로그에 비밀번호가 없다")
    void createUser(CapturedOutput output) throws Exception {
        signUp(NAME, "Test@Example.com", PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.locked").value(false))
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString("$2a$"))));

        assertThat(output).doesNotContain(PASSWORD);
    }

    @Test
    @DisplayName("대소문자만 다른 이메일로 가입하면 409")
    void createUserWithDuplicatedEmail() throws Exception {
        signUp(NAME, EMAIL, PASSWORD).andExpect(status().isCreated());

        signUp(NAME, "TEST@example.com", PASSWORD).andExpect(status().isConflict());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputs")
    @DisplayName("입력값이 규칙에 맞지 않으면 400이고 로그에 비밀번호가 없다")
    void createUserWithInvalidInput(
            String description, String name, String email, String password, String field, CapturedOutput output)
            throws Exception {
        signUp(name, email, password)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details." + field).isNotEmpty());

        assertThat(output).doesNotContain(password);
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of("이름 1자", "가", EMAIL, PASSWORD, "name"),
                Arguments.of("이름 21자", "가".repeat(21), EMAIL, PASSWORD, "name"),
                Arguments.of("이름 이모지 1개", "😀", EMAIL, PASSWORD, "name"),
                Arguments.of("이름 이모지 21개", "😀".repeat(21), EMAIL, PASSWORD, "name"),
                Arguments.of("이메일 형식 오류", NAME, "not-email", PASSWORD, "email"),
                Arguments.of("비밀번호 7자", NAME, EMAIL, "a".repeat(7), "password"),
                Arguments.of("비밀번호 65자", NAME, EMAIL, "a".repeat(65), "password"),
                Arguments.of("한글 비밀번호 25자", NAME, EMAIL, "가".repeat(25), "password"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
        "name, null",
        "name, '\"\"'",
        "name, '\"  \"'",
        "email, null",
        "email, '\"\"'",
        "email, '\"  \"'",
        "password, null",
        "password, '\"\"'",
        "password, '\"          \"'"
    })
    @DisplayName("필수값이 null이거나 비어 있거나 공백이면 400")
    void createUserWithBlankInput(String field, String jsonValue) throws Exception {
        Map<String, String> values =
                new HashMap<>(Map.of("name", "\"모플\"", "email", "\"test@example.com\"", "password", "\"password1\""));
        values.put(field, jsonValue);

        signUp("""
                {"name": %s, "email": %s, "password": %s}
                """.formatted(values.get("name"), values.get("email"), values.get("password")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details." + field).isNotEmpty());
    }

    @Test
    @DisplayName("필수값을 안 보내면 400")
    void createUserWithoutInput() throws Exception {
        signUp("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.name").isNotEmpty())
                .andExpect(jsonPath("$.details.email").isNotEmpty())
                .andExpect(jsonPath("$.details.password").isNotEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("boundaryInputs")
    @DisplayName("글자 수가 경계 안이면 가입된다")
    void createUserWithBoundaryInput(String description, String name, String password) throws Exception {
        signUp(name, EMAIL, password).andExpect(status().isCreated());
    }

    static Stream<Arguments> boundaryInputs() {
        return Stream.of(
                Arguments.of("이름 2자", "가".repeat(2), PASSWORD),
                Arguments.of("이름 20자", "가".repeat(20), PASSWORD),
                Arguments.of("이름 이모지 11개", "😀".repeat(11), PASSWORD),
                Arguments.of("이름 이모지 20개", "😀".repeat(20), PASSWORD),
                Arguments.of("비밀번호 8자", NAME, "a".repeat(8)),
                Arguments.of("비밀번호 64자", NAME, "a".repeat(64)),
                Arguments.of("한글 비밀번호 24자", NAME, "가".repeat(24)),
                Arguments.of("이모지 섞인 비밀번호 63자", NAME, "a".repeat(60) + "😀".repeat(3)));
    }

    private ResultActions signUp(String name, String email, String password) throws Exception {
        return signUp("""
                {"name": "%s", "email": "%s", "password": "%s"}
                """.formatted(name, email, password));
    }

    private ResultActions signUp(String body) throws Exception {
        return mockMvc.perform(post("/api/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
