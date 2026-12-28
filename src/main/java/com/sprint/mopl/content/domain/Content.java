package com.sprint.mopl.content.domain;

import com.sprint.mopl.content.api.event.ContentDeletedEvent;
import com.sprint.mopl.global.common.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.domain.AfterDomainEventPublication;
import org.springframework.data.domain.DomainEvents;

/** 작품. 삭제하면 {@link ContentDeletedEvent}를 발행한다. */
@Getter
@Entity
@Table(name = "contents")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Content extends BaseUpdatableEntity {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private ContentType type;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ContentSource source;

    private String externalId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<String> tags;

    @Column(columnDefinition = "text")
    private String thumbnailUrl;

    @Column(nullable = false)
    private boolean adminEdited;

    // 평점 합계와 리뷰 수는 ContentRepository의 원자적 UPDATE로만 바꾼다.
    @Column(nullable = false, updatable = false)
    private long ratingSum;

    @Column(nullable = false, updatable = false)
    private long reviewCount;

    private Instant deletedAt;

    @Transient
    @Getter(AccessLevel.NONE)
    private final List<Object> domainEvents = new ArrayList<>();

    /** 관리자가 직접 등록하는 작품을 만든다. */
    public static Content create(
            ContentType type, String title, String description, List<String> tags, String thumbnailUrl) {
        Content content = new Content();
        content.type = type;
        content.source = ContentSource.ADMIN;
        content.title = title;
        content.description = description;
        content.tags = List.copyOf(tags);
        content.thumbnailUrl = thumbnailUrl;
        return content;
    }

    /** 논리 삭제한다. 이미 삭제된 작품이면 아무 일도 하지 않는다. */
    public void delete() {
        if (deletedAt != null) {
            return;
        }
        deletedAt = Instant.now();
        domainEvents.add(new ContentDeletedEvent(getId()));
    }

    /** Spring Data가 {@code repository.save()}를 호출할 때 이벤트를 발행한다. */
    @DomainEvents
    List<Object> domainEvents() {
        return List.copyOf(domainEvents);
    }

    @AfterDomainEventPublication
    void clearDomainEvents() {
        domainEvents.clear();
    }
}
