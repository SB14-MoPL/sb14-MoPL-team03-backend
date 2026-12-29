package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.api.port.UserQueryPort;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class UserQueryServiceTest {

    @Autowired
    UserQueryPort userQueryPort;

    @Autowired
    UserRepository userRepository;

    @Test
    @DisplayName("가입한 회원만 있다고 답한다")
    void existsById() {
        User woody = userRepository.saveAndFlush(User.create("woody@example.com", "우디", "hash"));

        assertThat(userQueryPort.existsById(woody.getId())).isTrue();
        assertThat(userQueryPort.existsById(UUID.randomUUID())).isFalse();
    }

    @Test
    @DisplayName("잠긴 회원도 있는 회원이고, 잠겼다고 답한다")
    void isLocked() {
        User woody = userRepository.saveAndFlush(User.create("woody@example.com", "우디", "hash"));
        assertThat(userQueryPort.isLocked(woody.getId())).isFalse();

        ReflectionTestUtils.setField(woody, "locked", true); // TODO #17: 잠금 기능이 생기면 바꾼다
        userRepository.saveAndFlush(woody);

        assertThat(userQueryPort.isLocked(woody.getId())).isTrue();
        assertThat(userQueryPort.existsById(woody.getId())).isTrue();
    }
}
