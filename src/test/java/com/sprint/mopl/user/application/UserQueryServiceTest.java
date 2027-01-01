package com.sprint.mopl.user.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.api.UserSummary;
import com.sprint.mopl.user.api.port.UserQueryPort;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.List;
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

    @Test
    @DisplayName("여러 회원의 이름과 사진을 주고, 없는 회원은 뺀다")
    void findSummaries() {
        User woody = User.create("woody@example.com", "우디", "hash");
        ReflectionTestUtils.setField(woody, "profileImageUrl", "/images/woody.png"); // TODO #18: 사진 수정 기능이 생기면 바꾼다
        userRepository.saveAndFlush(woody);
        User buzz = userRepository.saveAndFlush(User.create("buzz@example.com", "버즈", "hash"));

        List<UserSummary> summaries =
                userQueryPort.findSummaries(List.of(woody.getId(), buzz.getId(), UUID.randomUUID()));

        assertThat(summaries)
                .containsExactlyInAnyOrder(
                        new UserSummary(woody.getId(), "우디", "/images/woody.png"),
                        new UserSummary(buzz.getId(), "버즈", null));
    }
}
