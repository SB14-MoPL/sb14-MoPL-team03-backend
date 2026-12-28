package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import com.sprint.mopl.user.domain.UserRole;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class AdminAccountInitializerIntegrationTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.flush();
    }

    @Test
    @DisplayName("관리자가 없으면 환경 변수 값으로 만든다")
    void createAdmin() {
        start("Admin@Example.com", "password1");

        User admin = findOnlyUser();
        assertThat(admin.getEmail()).isEqualTo("admin@example.com");
        assertThat(admin.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(admin.isLocked()).isFalse();
        assertThat(passwordEncoder.matches("password1", admin.getPasswordHash()))
                .isTrue();
    }

    @Test
    @DisplayName("설정을 바꿔 다시 시작해도 관리자는 하나이고 비밀번호가 그대로다")
    void keepExistingAdmin() {
        start("admin@example.com", "password1");
        String passwordHash = findOnlyUser().getPasswordHash();

        start("admin@example.com", "changed-password");
        start("other@example.com", "password1");

        User admin = findOnlyUser();
        assertThat(admin.getEmail()).isEqualTo("admin@example.com");
        assertThat(admin.getPasswordHash()).isEqualTo(passwordHash);
    }

    @Test
    @DisplayName("계정 정보가 비어 있으면 만들지 않는다")
    void skipWhenPropertiesEmpty() {
        start("", "");

        assertThat(userRepository.count()).isZero();
    }

    private void start(String email, String password) {
        new AdminAccountInitializer(userRepository, passwordEncoder, new AdminProperties(email, password))
                .run(new DefaultApplicationArguments());
    }

    private User findOnlyUser() {
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(1);
        return users.getFirst();
    }
}
