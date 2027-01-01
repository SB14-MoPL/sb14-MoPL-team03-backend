package com.sprint.mopl.follow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.follow.domain.FollowErrorCode;
import com.sprint.mopl.follow.domain.FollowRepository;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class FollowApplicationServiceTest {

    @Autowired
    FollowApplicationService followApplicationService;

    @Autowired
    FollowRepository followRepository;

    @Autowired
    UserRepository userRepository;

    private UUID woody;
    private UUID buzz;

    @BeforeEach
    void setUp() {
        woody = saveUser("woody@example.com", "우디");
        buzz = saveUser("buzz@example.com", "버즈");
    }

    @Test
    @DisplayName("없는 회원과 자기 자신은 팔로우할 수 없다")
    void rejectFollow() {
        assertError(
                () -> followApplicationService.follow(woody, UUID.randomUUID()), FollowErrorCode.FOLLOWEE_NOT_FOUND);
        assertError(() -> followApplicationService.follow(woody, woody), FollowErrorCode.SELF_FOLLOW);
    }

    @Test
    @DisplayName("잠긴 회원은 새로 팔로우할 수 없지만, 이미 한 팔로우는 남는다")
    void followLockedMember() {
        UUID followId = followApplicationService.follow(woody, buzz).getId();
        lock(buzz);

        assertError(() -> followApplicationService.follow(woody, buzz), FollowErrorCode.FOLLOWEE_LOCKED);
        assertThat(followRepository.existsById(followId)).isTrue();
    }

    private UUID saveUser(String email, String name) {
        return userRepository.saveAndFlush(User.create(email, name, "hash")).getId();
    }

    // TODO #17: 잠금 기능이 생기면 바꾼다
    private void lock(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        ReflectionTestUtils.setField(user, "locked", true);
        userRepository.saveAndFlush(user);
    }

    private void assertError(ThrowingCallable request, FollowErrorCode errorCode) {
        assertThatThrownBy(request).hasFieldOrPropertyWithValue("errorCode", errorCode);
    }
}
