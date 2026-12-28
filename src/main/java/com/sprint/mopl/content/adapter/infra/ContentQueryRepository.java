package com.sprint.mopl.content.adapter.infra;

import static com.sprint.mopl.content.domain.QContent.content;
import static com.sprint.mopl.content.domain.QReview.review;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sprint.mopl.content.application.dto.ReviewView;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** 조인이 필요한 조회를 모은다. 엔티티끼리는 ID로만 참조하므로 조인 조건을 직접 적는다. */
@Repository
@RequiredArgsConstructor
public class ContentQueryRepository {

    private final JPAQueryFactory queryFactory;

    public Optional<ReviewView> findReview(UUID reviewId) {
        return Optional.ofNullable(queryFactory
                .select(Projections.constructor(
                        ReviewView.class,
                        review.id,
                        review.contentId,
                        content.title,
                        review.authorId,
                        review.rating,
                        review.body))
                .from(review)
                .join(content)
                .on(content.id.eq(review.contentId))
                .where(review.id.eq(reviewId), review.deletedAt.isNull(), content.deletedAt.isNull())
                .fetchOne());
    }
}
