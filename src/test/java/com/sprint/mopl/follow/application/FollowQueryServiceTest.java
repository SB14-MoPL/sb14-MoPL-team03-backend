package com.sprint.mopl.follow.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.follow.domain.Follow;
import com.sprint.mopl.follow.domain.FollowRepository;
import com.sprint.mopl.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/** 우디와 제시가 버즈를 팔로우하고, 버즈는 아무도 팔로우하지 않는다. */
@IntegrationTest
@Transactional
class FollowQueryServiceTest {

    @Autowired
    FollowQueryService followQueryService;

    @Autowired
    FollowRepository followRepository;

    private final UUID woody = UUID.randomUUID();
    private final UUID jessie = UUID.randomUUID();
    private final UUID buzz = UUID.randomUUID();

    private Follow woodyToBuzz;

    @BeforeEach
    void setUp() {
        woodyToBuzz = followRepository.saveAndFlush(Follow.create(woody, buzz));
        followRepository.saveAndFlush(Follow.create(jessie, buzz));
    }

    @Test
    @DisplayName("팔로워 수와 팔로우 수를 방향에 맞게 센다")
    void count() {
        assertThat(followQueryService.countFollowers(buzz)).isEqualTo(2);
        assertThat(followQueryService.countFollowings(buzz)).isZero();
        assertThat(followQueryService.countFollowers(woody)).isZero();
        assertThat(followQueryService.countFollowings(woody)).isEqualTo(1);
    }

    @Test
    @DisplayName("내가 팔로우한 관계만 찾고, 상대가 나를 팔로우한 것은 찾지 않는다")
    void findMyFollow() {
        assertThat(followQueryService.findMyFollow(woody, buzz))
                .map(Follow::getId)
                .contains(woodyToBuzz.getId());
        assertThat(followQueryService.findMyFollow(buzz, woody)).isEmpty();
    }

    @Test
    @DisplayName("알림 받을 팔로워 ID를 모두 준다")
    void findFollowerIds() {
        assertThat(followQueryService.findFollowerIds(buzz)).containsExactlyInAnyOrder(woody, jessie);
        assertThat(followQueryService.findFollowerIds(woody)).isEmpty();
    }
}
