package com.sprint.mopl.follow.api.port;

import java.util.List;
import java.util.UUID;

/** 다른 모듈이 팔로우 관계를 물어볼 때 쓴다. */
public interface FollowQueryPort {

    /** 이 회원을 팔로우한 회원 ID를 모두 준다. 알림 받을 사람을 찾는 용도이며, 화면에는 명단을 주지 않는다. */
    List<UUID> findFollowerIds(UUID followeeId);
}
