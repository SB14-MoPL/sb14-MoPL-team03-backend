package com.sprint.mopl.follow.application;

import com.sprint.mopl.follow.api.event.FollowCreatedEvent;
import com.sprint.mopl.follow.domain.Follow;
import com.sprint.mopl.follow.domain.FollowErrorCode;
import com.sprint.mopl.follow.domain.FollowRepository;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.user.api.port.UserQueryPort;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FollowCommandService {

    private final FollowRepository followRepository;
    private final UserQueryPort userQueryPort;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Follow follow(UUID followerId, UUID followeeId) {
        // 1. 팔로우할 수 있는 상대인지 확인한다 — 자기 자신은 Follow가 거절한다
        Follow follow = Follow.create(followerId, followeeId);
        validateFolloweeExists(followeeId);
        validateFolloweeNotLocked(followeeId);
        validateNotFollowing(followerId, followeeId);

        // 2. 팔로우를 저장한다
        Follow savedFollow = saveUnlessDuplicated(follow);

        // 3. 상대에게 알림이 가도록 새 팔로우를 알린다
        eventPublisher.publishEvent(new FollowCreatedEvent(savedFollow.getId(), followerId, followeeId));
        return savedFollow;
    }

    @Transactional
    public void unfollow(UUID memberId, UUID followId) {
        // 1. 내가 시작한 팔로우인지 확인한다
        Follow follow = followRepository
                .findById(followId)
                .orElseThrow(() -> new MoplException(FollowErrorCode.FOLLOW_NOT_FOUND));
        if (!follow.isStartedBy(memberId)) {
            throw new MoplException(FollowErrorCode.NOT_MY_FOLLOW);
        }

        // 2. 팔로우를 지운다
        followRepository.delete(follow);
    }

    private void validateFolloweeExists(UUID followeeId) {
        if (!userQueryPort.existsById(followeeId)) {
            throw new MoplException(FollowErrorCode.FOLLOWEE_NOT_FOUND);
        }
    }

    private void validateFolloweeNotLocked(UUID followeeId) {
        if (userQueryPort.isLocked(followeeId)) {
            throw new MoplException(FollowErrorCode.FOLLOWEE_LOCKED);
        }
    }

    private void validateNotFollowing(UUID followerId, UUID followeeId) {
        if (followRepository.existsByFollowerIdAndFolloweeId(followerId, followeeId)) {
            throw new MoplException(FollowErrorCode.ALREADY_FOLLOWING);
        }
    }

    /** 동시에 두 번 요청하면 둘 다 확인을 통과할 수 있다. 이때는 DB 유니크 키가 하나만 남긴다. */
    private Follow saveUnlessDuplicated(Follow follow) {
        try {
            return followRepository.saveAndFlush(follow);
        } catch (DataIntegrityViolationException e) {
            throw new MoplException(FollowErrorCode.ALREADY_FOLLOWING, Map.of(), e);
        }
    }
}
