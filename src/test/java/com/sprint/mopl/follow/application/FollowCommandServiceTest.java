package com.sprint.mopl.follow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.follow.api.event.FollowCreatedEvent;
import com.sprint.mopl.follow.domain.Follow;
import com.sprint.mopl.follow.domain.FollowErrorCode;
import com.sprint.mopl.follow.domain.FollowRepository;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.support.IntegrationTest;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

/** 동시 요청은 서로 다른 트랜잭션이어야 하므로 @Transactional을 쓰지 않고 직접 지운다. */
@IntegrationTest
@RecordApplicationEvents
class FollowCommandServiceTest {

    @Autowired
    FollowCommandService followCommandService;

    @Autowired
    FollowRepository followRepository;

    @Autowired
    ApplicationEvents events;

    private final UUID woody = UUID.randomUUID();
    private final UUID buzz = UUID.randomUUID();

    @AfterEach
    void tearDown() {
        followRepository.deleteAll();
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
    @DisplayName("이미 팔로우한 회원은 다시 팔로우할 수 없다")
    void rejectFollow() {
        followCommandService.follow(woody, buzz);

        assertError(() -> followCommandService.follow(woody, buzz), FollowErrorCode.ALREADY_FOLLOWING);
        assertThat(events.stream(FollowCreatedEvent.class)).hasSize(1);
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

    private void assertError(ThrowingCallable request, FollowErrorCode errorCode) {
        assertThatThrownBy(request).hasFieldOrPropertyWithValue("errorCode", errorCode);
    }
}
