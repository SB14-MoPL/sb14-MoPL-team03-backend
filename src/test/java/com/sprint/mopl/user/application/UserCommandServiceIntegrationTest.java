package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.application.command.CreateUserCommand;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserErrorCode;
import com.sprint.mopl.user.domain.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class UserCommandServiceIntegrationTest {

    @Autowired
    UserCommandService userCommandService;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("가입하면 이메일은 소문자, 권한은 USER, 잠기지 않은 상태로 저장된다")
    void create() {
        User user = userCommandService.create(new CreateUserCommand("Test@Example.com", "모플", "password1"));

        assertThat(user.getId()).isNotNull();
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getName()).isEqualTo("모플");
        assertThat(user.getRole()).isEqualTo(UserRole.USER);
        assertThat(user.isLocked()).isFalse();
    }

    @Test
    @DisplayName("비밀번호는 해시로 저장된다")
    void createHashesPassword() {
        User user = userCommandService.create(new CreateUserCommand("test@example.com", "모플", "password1"));

        assertThat(user.getPasswordHash()).isNotEqualTo("password1");
        assertThat(passwordEncoder.matches("password1", user.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("대소문자만 다른 이메일로 가입하면 중복 예외가 발생한다")
    void createWithDuplicatedEmail() {
        userCommandService.create(new CreateUserCommand("test@example.com", "모플", "password1"));

        assertThatThrownBy(
                        () -> userCommandService.create(new CreateUserCommand("TEST@example.com", "모플2", "password2")))
                .isInstanceOfSatisfying(
                        MoplException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(UserErrorCode.EMAIL_DUPLICATED));
    }
}
