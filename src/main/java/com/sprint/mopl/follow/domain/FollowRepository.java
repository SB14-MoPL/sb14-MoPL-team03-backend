package com.sprint.mopl.follow.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FollowRepository extends JpaRepository<Follow, UUID> {

    boolean existsByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);

    Optional<Follow> findByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);

    /** 이 회원을 팔로우한 사람 수 */
    long countByFolloweeId(UUID followeeId);

    /** 이 회원이 팔로우한 사람 수 */
    long countByFollowerId(UUID followerId);

    @Query("select f.followerId from Follow f where f.followeeId = :followeeId")
    List<UUID> findFollowerIdsByFolloweeId(UUID followeeId);
}
