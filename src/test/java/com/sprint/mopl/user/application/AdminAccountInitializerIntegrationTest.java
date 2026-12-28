package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import com.sprint.mopl.user.domain.UserRole;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Propagation;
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

    @ParameterizedTest(name = "이메일 [{0}], 비밀번호 [{1}]")
    @CsvSource(
            nullValues = "null",
            value = {
                "'', ''",
                "null, password1",
                "'', password1",
                "' ', password1",
                "admin@example.com, null",
                "admin@example.com, ''",
                "admin@example.com, ' '"
            })
    @DisplayName("계정 정보가 하나라도 비어 있으면 만들지 않는다")
    void skipWhenPropertiesEmpty(String email, String password) {
        start(email, password);

        assertThat(userRepository.count()).isZero();
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED) // 실제 서버처럼 트랜잭션 없이
    @DisplayName("일반 회원이 이미 쓰는 이메일이면 예외가 발생한다")
    void failWhenEmailUsedByUser() {
        userRepository.saveAndFlush(User.create("admin@example.com", "모플", "hash"));
        try {
            assertThatThrownBy(() -> start("admin@example.com", "password1"))
                    .isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            userRepository.deleteAll();
        }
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
