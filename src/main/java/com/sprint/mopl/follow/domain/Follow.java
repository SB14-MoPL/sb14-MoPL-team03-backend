package com.sprint.mopl.follow.domain;

import com.sprint.mopl.global.common.BaseEntity;
import com.sprint.mopl.global.exception.MoplException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 한 회원이 다른 회원을 따르는 관계. 방향이 있어 A→B와 B→A는 서로 다른 팔로우다. */
@Getter
@Entity
@Table(name = "follows")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Follow extends BaseEntity {

    /** 팔로우한 회원 */
    @Column(nullable = false, updatable = false)
    private UUID followerId;

    /** 팔로우를 받은 회원 */
    @Column(nullable = false, updatable = false)
    private UUID followeeId;

    public static Follow create(UUID followerId, UUID followeeId) {
        if (followerId.equals(followeeId)) {
            throw new MoplException(FollowErrorCode.SELF_FOLLOW);
        }
        Follow follow = new Follow();
        follow.followerId = followerId;
        follow.followeeId = followeeId;
        return follow;
    }

    public boolean isStartedBy(UUID memberId) {
        return followerId.equals(memberId);
    }
}
