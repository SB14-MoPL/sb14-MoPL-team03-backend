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
}
