package com.sprint.mopl.content.domain;

import com.sprint.mopl.global.common.BaseUpdatableEntity;
import com.sprint.mopl.global.exception.MoplException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** 작품 리뷰. 작품과 작성자는 ID로만 참조한다. */
@Getter
@Entity
@Table(name = "reviews")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review extends BaseUpdatableEntity {

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    private static final int MAX_BODY_LENGTH = 1000;

    @Column(nullable = false, updatable = false)
    private UUID contentId;

    @Column(nullable = false, updatable = false)
    private UUID authorId;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = MAX_BODY_LENGTH)
    private String body;

    /** 작품이 삭제돼 함께 숨긴 시각. 작성자가 직접 지운 리뷰는 행을 삭제한다. */
    private Instant deletedAt;

    public static Review create(UUID contentId, UUID authorId, int rating, String body) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new MoplException(ContentErrorCode.INVALID_RATING);
        }
        if (body == null || body.isBlank() || body.length() > MAX_BODY_LENGTH) {
            throw new MoplException(ContentErrorCode.INVALID_REVIEW_BODY);
        }
        Review review = new Review();
        review.contentId = contentId;
        review.authorId = authorId;
        review.rating = rating;
        review.body = body;
        return review;
    }

    public void validateAuthor(UUID userId) {
        if (!authorId.equals(userId)) {
            throw new MoplException(ContentErrorCode.REVIEW_FORBIDDEN);
        }
    }
}
