package com.sprint.mopl.content.domain;

import com.sprint.mopl.global.common.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "reviews")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review extends BaseUpdatableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = false)
    private Content content;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(name = "rating", nullable = false)
    private short rating;

    @Column(name = "body", nullable = false)
    private String body;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    private Review(Content content, UUID authorId, short rating, String body) {
        this.content = content;
        this.authorId = authorId;
        this.rating = rating;
        this.body = body;
    }

    public static Review create(Content content, UUID authorId, int rating, String body) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("평점은 1점 이상 5점 이하여야 함");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("리뷰 내용은 비어 있을 수 없음");
        }

        return new Review(content, authorId, (short) rating, body.trim());
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }
}
