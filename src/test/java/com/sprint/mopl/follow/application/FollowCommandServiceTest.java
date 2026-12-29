package com.sprint.mopl.follow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.follow.api.event.FollowCreatedEvent;
import com.sprint.mopl.follow.domain.Follow;
import com.sprint.mopl.follow.domain.FollowErrorCode;
import com.sprint.mopl.follow.domain.FollowRepository;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.util.ReflectionTestUtils;

/** 동시 요청은 서로 다른 트랜잭션이어야 하므로 @Transactional을 쓰지 않고 직접 지운다. */
@IntegrationTest
@RecordApplicationEvents
class FollowCommandServiceTest {

    @Autowired
    FollowCommandService followCommandService;

    @Autowired
    FollowRepository followRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ApplicationEvents events;

    private UUID woody;
    private UUID buzz;

    @BeforeEach
    void setUp() {
        woody = saveUser("woody@example.com", "우디");
        buzz = saveUser("buzz@example.com", "버즈");
    }

    @AfterEach
    void tearDown() {
        followRepository.deleteAll();
        userRepository.deleteAllById(List.of(woody, buzz));
    }

    @Test
    @DisplayName("팔로우하면 저장하고, 팔로우 ID를 사건 ID로 담아 알린다")
    void follow() {
        Follow follow = followCommandService.follow(woody, buzz);

        assertThat(followRepository.existsById(follow.getId())).isTrue();
        assertThat(events.stream(FollowCreatedEvent.class))
                .containsExactly(new FollowCreatedEvent(follow.getId(), woody, buzz));
    }

    @Test
    @DisplayName("없는 회원과 이미 팔로우한 회원은 팔로우할 수 없다")
    void rejectFollow() {
        followCommandService.follow(woody, buzz);

        assertError(() -> followCommandService.follow(woody, UUID.randomUUID()), FollowErrorCode.FOLLOWEE_NOT_FOUND);
        assertError(() -> followCommandService.follow(woody, buzz), FollowErrorCode.ALREADY_FOLLOWING);
        assertThat(events.stream(FollowCreatedEvent.class)).hasSize(1);
    }

    @Test
    @DisplayName("잠긴 회원은 새로 팔로우할 수 없지만, 이미 한 팔로우는 남고 취소할 수 있다")
    void followLockedMember() {
        UUID followId = followCommandService.follow(woody, buzz).getId();
        lock(buzz);

        assertError(() -> followCommandService.follow(woody, buzz), FollowErrorCode.FOLLOWEE_LOCKED);
        assertThat(followRepository.existsById(followId)).isTrue();

        followCommandService.unfollow(woody, followId);
        assertThat(followRepository.existsById(followId)).isFalse();
    }

    @Test
    @DisplayName("동시에 두 번 팔로우해도 팔로우와 이벤트는 하나다")
    void followConcurrently() throws Exception {
        CyclicBarrier startTogether = new CyclicBarrier(2);
        Callable<Boolean> request = () -> {
            startTogether.await();
            try {
                followCommandService.follow(woody, buzz);
                return true;
            } catch (MoplException e) {
                assertThat(e.getErrorCode()).isEqualTo(FollowErrorCode.ALREADY_FOLLOWING);
                return false;
            }
        };

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> first = executor.submit(request);
            Future<Boolean> second = executor.submit(request);
            assertThat(List.of(first.get(), second.get())).containsExactlyInAnyOrder(true, false);
        }

        assertThat(followRepository.count()).isEqualTo(1);
        assertThat(events.stream(FollowCreatedEvent.class)).hasSize(1);
    }

    @Test
    @DisplayName("내가 시작한 팔로우만 취소할 수 있다")
    void unfollow() {
        UUID followId = followCommandService.follow(woody, buzz).getId();

        assertError(() -> followCommandService.unfollow(buzz, followId), FollowErrorCode.NOT_MY_FOLLOW);
        assertThat(followRepository.existsById(followId)).isTrue();

        followCommandService.unfollow(woody, followId);
        assertThat(followRepository.existsById(followId)).isFalse();
        assertError(() -> followCommandService.unfollow(woody, followId), FollowErrorCode.FOLLOW_NOT_FOUND);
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
