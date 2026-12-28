package com.sprint.mopl.content.domain;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Optional<Review> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByContentIdAndAuthorId(UUID contentId, UUID authorId);

    /** 행을 지우고 지운 개수를 반환한다. 동시에 두 번 지워도 한쪽만 1을 받는다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Review r where r.id = :reviewId")
    int deleteRow(UUID reviewId);

    /** 작품에 달린 리뷰를 모두 숨긴다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Review r set r.deletedAt = :deletedAt where r.contentId = :contentId and r.deletedAt is null")
    int hideAllByContentId(UUID contentId, Instant deletedAt);
}
