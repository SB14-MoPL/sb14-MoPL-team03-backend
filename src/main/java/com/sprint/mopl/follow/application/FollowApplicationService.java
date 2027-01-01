package com.sprint.mopl.follow.application;

import com.sprint.mopl.follow.domain.Follow;
import com.sprint.mopl.follow.domain.FollowErrorCode;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.user.api.port.UserQueryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 회원 모듈에 상대를 확인하고 팔로우한다. */
@Service
@RequiredArgsConstructor
public class FollowApplicationService {

    private final UserQueryPort userQueryPort;
    private final FollowCommandService followCommandService;

    @Transactional
    public Follow follow(UUID followerId, UUID followeeId) {
        // 1. 팔로우를 받을 수 있는 회원인지 확인한다
        validateFolloweeExists(followeeId);
        validateFolloweeNotLocked(followeeId);

        // 2. 팔로우한다
        return followCommandService.follow(followerId, followeeId);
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
}
