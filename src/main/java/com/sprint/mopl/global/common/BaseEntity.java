package com.sprint.mopl.global.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 모든 엔티티의 공통 부모. UUIDv7 식별자와 생성 시각을 자동으로 관리한다.
 *
 * <p>저장한 뒤 수정 시각을 기록할 필요가 없는 테이블이 직접 상속한다. 수정 시각이 필요하면 {@link BaseUpdatableEntity}, 논리
 * 삭제까지 필요하면 {@link BaseSoftDeleteEntity}를 상속한다.
 *
 * <pre>{@code
 * @Entity
 * public class Follow extends BaseEntity { ... }
 * }</pre>
 */
@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
