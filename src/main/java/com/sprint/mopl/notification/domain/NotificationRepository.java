package com.sprint.mopl.notification.domain;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    long countByReceiverIdAndReadAtIsNull(UUID receiverId);

    /**
     * 기준 알림(수정 시각, ID)까지의 안 읽은 알림을 읽음으로 바꾸고 바꾼 개수를 반환한다.
     *
     * <p>엔티티로 바꾸면 수정 시각도 갱신돼 목록 순서가 달라지므로 UPDATE로 처리한다.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Notification n
            set n.readAt = :readAt
            where n.receiverId = :receiverId
              and n.readAt is null
              and (n.updatedAt < :throughUpdatedAt
                or (n.updatedAt = :throughUpdatedAt and n.id <= :throughId))
            """)
    int markReadThrough(UUID receiverId, Instant throughUpdatedAt, UUID throughId, Instant readAt);
}
