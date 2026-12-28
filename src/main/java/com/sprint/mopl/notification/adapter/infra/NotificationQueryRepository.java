package com.sprint.mopl.notification.adapter.infra;

import static com.sprint.mopl.notification.domain.QNotification.notification;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.notification.application.dto.NotificationView;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** 알림 목록 조회. 수정 시각 순이고 같으면 ID 순이다. */
@Repository
@RequiredArgsConstructor
public class NotificationQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 커서 다음 알림부터 {@code size}개를 조회한다. 첫 페이지는 커서 두 값이 모두 null이다.
     *
     * @param cursorUpdatedAt 앞 페이지 마지막 알림의 수정 시각
     * @param cursorId 앞 페이지 마지막 알림의 ID
     */
    public List<NotificationView> findPage(
            UUID receiverId, Instant cursorUpdatedAt, UUID cursorId, int size, SortDirection direction) {
        boolean ascending = direction == SortDirection.ASCENDING;
        return queryFactory
                .select(Projections.constructor(
                        NotificationView.class,
                        notification.id,
                        notification.receiverId,
                        notification.eventId,
                        notification.kind,
                        notification.title,
                        notification.body,
                        notification.conversationId,
                        notification.createdAt,
                        notification.updatedAt,
                        notification.readAt))
                .from(notification)
                .where(notification.receiverId.eq(receiverId), afterCursor(cursorUpdatedAt, cursorId, ascending))
                .orderBy(
                        ascending ? notification.updatedAt.asc() : notification.updatedAt.desc(),
                        ascending ? notification.id.asc() : notification.id.desc())
                .limit(size)
                .fetch();
    }

    public long countByReceiverId(UUID receiverId) {
        return queryFactory
                .select(notification.count())
                .from(notification)
                .where(notification.receiverId.eq(receiverId))
                .fetchOne();
    }

    private BooleanExpression afterCursor(Instant updatedAt, UUID id, boolean ascending) {
        if (updatedAt == null || id == null) {
            return null;
        }
        BooleanExpression sameTime = notification.updatedAt.eq(updatedAt);
        return ascending
                ? notification.updatedAt.gt(updatedAt).or(sameTime.and(notification.id.gt(id)))
                : notification.updatedAt.lt(updatedAt).or(sameTime.and(notification.id.lt(id)));
    }
}
