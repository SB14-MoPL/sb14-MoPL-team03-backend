package com.sprint.mopl.global.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.global.exception.CommonErrorCode;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

class LoginUserIdResolverTest {

    @Test
    @DisplayName("임시 회원 ID 헤더는 로컬에서만 받고 운영에서는 401로 거절한다")
    void temporaryHeaderIsRejectedInProd() {
        UUID userId = UUID.randomUUID();

        assertThat(resolve(userId.toString(), "local")).isEqualTo(userId);
        assertUnauthorized(userId.toString(), "prod");
        assertUnauthorized(userId.toString(), "prod", "local");
        assertUnauthorized("잘못된 값", "local");
    }

    private void assertUnauthorized(String header, String... profiles) {
        assertThatThrownBy(() -> resolve(header, profiles))
                .hasFieldOrPropertyWithValue("errorCode", CommonErrorCode.UNAUTHORIZED);
    }

    private UUID resolve(String header, String... profiles) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(profiles);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", header);
        return new LoginUserIdResolver(environment).resolveArgument(null, null, new ServletWebRequest(request), null);
    }
}
