package com.sprint.mopl.content.domain;

import com.sprint.mopl.global.common.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jdk.jfr.ContentType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(name = "contents")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Content extends BaseUpdatableEntity {

    @Column(name = "catalog_no", nullable = false, insertable = false, updatable = false)
    private Long catalogNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10)
    private ContentType type; // enum

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private ContentSource source; // enum

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", nullable = false, columnDefinition = "JSON")
    private List<String> tags = new ArrayList<>();

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "adminEdited", nullable = false)
    private boolean adminEdited;

    @Column(name = "rating_sum", nullable = false)
    private long ratingSum;

    @Column(name = "review_count", nullable = false)
    private long reviewCount;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    private Content(
            ContentType type,
            ContentSource source,
            String externalId,
            String title,
            String description,
            List<String> tags,
            String thumbnailUrl,
            boolean adminEdited) {
        this.type = type;
        this.source = source;
        this.externalId = externalId;
        this.title = title;
        this.description = description;
        this.tags = (tags != null) ? new ArrayList<>(tags) : new ArrayList<>();
        this.thumbnailUrl = thumbnailUrl;
        this.adminEdited = adminEdited;
        this.ratingSum = 0L;
        this.reviewCount = 0L;
    }

    // 관리자가 직접 등록 시 사용함
    public static Content createFromAdmin(
            ContentType type, String title, String description, List<String> tags, String thumbnailUrl) {
        validateRequiredFields(type, title, description);
        return new Content(
                type, ContentSource.ADMIN, null, title.trim(), description.trim(), tags, thumbnailUrl, false);
    }

    // 외부 API => 배치 수집 시 사용함
    public static Content createFromExternal(
            ContentType type,
            ContentSource source,
            String externalId,
            String title,
            String description,
            List<String> tags,
            String thumbnailUrl) {
        validateRequiredFields(type, title, description);
        if (source == null || source == ContentSource.ADMIN) {
            throw new IllegalArgumentException("외부 수집 콘텐츠의 source는 TMDB 또는 SPORTS_DB여야 함");
        }
        if (externalId == null || externalId.isBlank()) {
            throw new IllegalArgumentException("외부 수집 콘텐츠는 externalId가 필수입니다.");
        }

        return new Content(type, source, externalId, title, description, tags, thumbnailUrl, false);
    }

    private static void validateRequiredFields(ContentType type, String title, String description) {
        if (type == null) {
            throw new IllegalArgumentException("작품 유형(type)은 필수임");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("작품 제목은 비어 있을 수 없음");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("작품 설명은 비어 있을 수 없음");
        }
    }

    public double getRating() {
        if (this.reviewCount == 0) {
            return 0.0;
        }
        return (double) this.ratingSum / this.reviewCount;
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }
}
