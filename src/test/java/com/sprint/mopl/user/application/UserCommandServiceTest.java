package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.user.application.command.CreateUserCommand;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserErrorCode;
import com.sprint.mopl.user.domain.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserCommandServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserCommandService userCommandService;

    @Test
    @DisplayName("동시에 가입해 DB 유니크 키에 걸려도 이메일 중복 예외로 바꾼다")
    void createWhenUniqueKeyViolated() {
        given(userRepository.existsByEmail("test@example.com")).willReturn(false);
        given(passwordEncoder.encode("password1")).willReturn("hash");
        given(userRepository.saveAndFlush(any(User.class))).willThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(
                        () -> userCommandService.create(new CreateUserCommand("test@example.com", "모플", "password1")))
                .isInstanceOfSatisfying(
                        MoplException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(UserErrorCode.EMAIL_DUPLICATED));
    }

    @Test
    @DisplayName("커맨드를 출력해도 비밀번호가 나오지 않는다")
    void commandHidesPassword() {
        CreateUserCommand command = new CreateUserCommand("test@example.com", "모플", "password1");

        assertThat(command.toString()).doesNotContain("password1");
    }
}
