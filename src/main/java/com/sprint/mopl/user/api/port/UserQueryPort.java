package com.sprint.mopl.user.api.port;

import java.util.UUID;

/** 다른 모듈이 회원 정보를 물어볼 때 쓴다. */
public interface UserQueryPort {

    /** 가입한 회원인지 확인한다. 잠긴 회원도 있는 회원이다. */
    boolean existsById(UUID userId);

    /** 잠긴 회원인지 확인한다. 잠긴 회원에게는 새 팔로우와 DM을 보낼 수 없다. 없는 회원이면 false다. */
    boolean isLocked(UUID userId);
}
