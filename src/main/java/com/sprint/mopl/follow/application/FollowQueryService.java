package com.sprint.mopl.follow.application;

import com.sprint.mopl.follow.api.port.FollowQueryPort;
import com.sprint.mopl.follow.domain.Follow;
import com.sprint.mopl.follow.domain.FollowRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FollowQueryService implements FollowQueryPort {

    private final FollowRepository followRepository;

    public long countFollowers(UUID memberId) {
        return followRepository.countByFolloweeId(memberId);
    }

    public long countFollowings(UUID memberId) {
        return followRepository.countByFollowerId(memberId);
    }

    /** 내가 상대를 팔로우한 관계를 찾는다. 상대가 나를 팔로우한 것은 해당하지 않는다. */
    public Optional<Follow> findMyFollow(UUID memberId, UUID followeeId) {
        return followRepository.findByFollowerIdAndFolloweeId(memberId, followeeId);
    }

    @Override
    public List<UUID> findFollowerIds(UUID followeeId) {
        return followRepository.findFollowerIdsByFolloweeId(followeeId);
    }
}
