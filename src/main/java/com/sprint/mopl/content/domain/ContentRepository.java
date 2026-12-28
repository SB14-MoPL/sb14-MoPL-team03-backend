package com.sprint.mopl.content.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ContentRepository extends JpaRepository<Content, UUID> {

    Optional<Content> findByIdAndDeletedAtIsNull(UUID id);

    /** 리뷰 한 건의 평점을 집계에 더한다. 삭제됐거나 없는 작품이면 0을 반환한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Content c
            set c.ratingSum = c.ratingSum + :rating, c.reviewCount = c.reviewCount + 1
            where c.id = :contentId and c.deletedAt is null
            """)
    int addRating(UUID contentId, int rating);

    /** 리뷰 한 건의 평점을 집계에서 뺀다. 삭제됐거나 없는 작품이면 0을 반환한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Content c
            set c.ratingSum = c.ratingSum - :rating, c.reviewCount = c.reviewCount - 1
            where c.id = :contentId and c.deletedAt is null
            """)
    int subtractRating(UUID contentId, int rating);
}
