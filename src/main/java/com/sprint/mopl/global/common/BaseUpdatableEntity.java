package com.sprint.mopl.global.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.LastModifiedDate;

/**
 * 수정되는 엔티티의 공통 부모. {@link BaseEntity}에 수정 시각을 더해 자동으로 관리한다.
 *
 * <pre>{@code
 * @Entity
 * public class User extends BaseUpdatableEntity { ... }
 * }</pre>
 */
@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class BaseUpdatableEntity extends BaseEntity {

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;
}
