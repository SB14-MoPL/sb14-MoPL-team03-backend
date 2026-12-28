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

        assertThat(resolve("local", userId.toString())).isEqualTo(userId);
        assertUnauthorized("prod", userId.toString());
        assertUnauthorized("local", "잘못된 값");
    }

    private void assertUnauthorized(String profile, String header) {
        assertThatThrownBy(() -> resolve(profile, header))
                .hasFieldOrPropertyWithValue("errorCode", CommonErrorCode.UNAUTHORIZED);
    }

    private UUID resolve(String profile, String header) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(profile);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", header);
        return new LoginUserIdResolver(environment).resolveArgument(null, null, new ServletWebRequest(request), null);
    }
}
