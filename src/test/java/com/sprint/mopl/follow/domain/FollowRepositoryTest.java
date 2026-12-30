package com.sprint.mopl.follow.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class FollowRepositoryTest {

    @Autowired
    FollowRepository followRepository;

    private final UUID woody = UUID.randomUUID();
    private final UUID buzz = UUID.randomUUID();

    @Test
    @DisplayName("서로 팔로우하면 방향이 다른 두 관계로 저장된다")
    void saveBothDirections() {
        Follow woodyToBuzz = followRepository.saveAndFlush(Follow.create(woody, buzz));
        Follow buzzToWoody = followRepository.saveAndFlush(Follow.create(buzz, woody));

        assertThat(woodyToBuzz.getId()).isNotEqualTo(buzzToWoody.getId());
        assertThat(woodyToBuzz.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("같은 회원을 두 번 팔로우하면 DB가 막는다")
    void rejectDuplicate() {
        followRepository.saveAndFlush(Follow.create(woody, buzz));

        assertThatThrownBy(() -> followRepository.saveAndFlush(Follow.create(woody, buzz)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("자기 자신은 팔로우할 수 없다")
    void rejectSelfFollow() {
        assertThatThrownBy(() -> Follow.create(woody, woody))
                .hasFieldOrPropertyWithValue("errorCode", FollowErrorCode.SELF_FOLLOW);
    }
}
