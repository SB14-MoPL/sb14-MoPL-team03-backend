package com.sprint.mopl.user.api.port;

import com.sprint.mopl.user.api.UserSummary;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** 다른 모듈이 회원 정보를 물어볼 때 쓴다. */
public interface UserQueryPort {

    /** 가입한 회원인지 확인한다. 잠긴 회원도 있는 회원이다. */
    boolean existsById(UUID userId);

    /** 잠긴 회원인지 확인한다. 잠긴 회원에게는 새 팔로우와 DM을 보낼 수 없다. 없는 회원이면 false다. */
    boolean isLocked(UUID userId);

    /** 여러 회원의 이름과 사진을 한 번에 준다. 없는 회원은 빠지고, 순서는 요청한 순서와 다를 수 있다. */
    List<UserSummary> findSummaries(Collection<UUID> userIds);
}
