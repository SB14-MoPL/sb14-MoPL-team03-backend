package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import com.sprint.mopl.user.domain.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminAccountInitializerTest {

    private static final AdminProperties PROPERTIES = new AdminProperties("admin@example.com", "password1");

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("다른 서버가 먼저 관리자를 만들어도 서버가 멈추지 않는다")
    void ignoreDuplicatedAdmin() {
        given(userRepository.existsByRole(UserRole.ADMIN)).willReturn(false, true);
        given(passwordEncoder.encode("password1")).willReturn("hash");
        given(userRepository.saveAndFlush(any(User.class))).willThrow(new DataIntegrityViolationException("duplicate"));
        AdminAccountInitializer initializer = new AdminAccountInitializer(userRepository, passwordEncoder, PROPERTIES);

        assertThatCode(() -> initializer.run(new DefaultApplicationArguments())).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("설정을 출력해도 비밀번호가 나오지 않는다")
    void propertiesHidePassword() {
        assertThat(PROPERTIES.toString()).doesNotContain("password1");
    }
}
