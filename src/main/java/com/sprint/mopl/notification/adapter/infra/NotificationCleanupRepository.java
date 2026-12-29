package com.sprint.mopl.notification.adapter.infra;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * 오래된 알림 데이터를 나눠 지운다. 지운 개수를 반환한다.
 *
 * <p>조건으로 바로 지우면 인덱스가 없는 시각 열을 훑으며 다른 행까지 잠그므로, 먼저 찾고 기본 키로 조금씩 지운다.
 */
@Repository
@RequiredArgsConstructor
public class NotificationCleanupRepository {

    private final JdbcClient jdbcClient;

    public int deleteNotificationsReadUntil(Instant readUntil, int size) {
        List<byte[]> ids = jdbcClient
                .sql("select id from notifications where read_at <= :readUntil limit :size")
                .param("readUntil", toUtc(readUntil))
                .param("size", size)
                .query((row, rowNumber) -> row.getBytes("id"))
                .list();
        if (ids.isEmpty()) {
            return 0;
        }
        return jdbcClient
                .sql("delete from notifications where id in (:ids)")
                .param("ids", ids)
                .update();
    }

    public int deleteEventsProcessedUntil(Instant processedUntil, int size) {
        List<Object[]> keys = jdbcClient
                .sql("""
                        select receiver_id, event_id from notification_events
                        where processed_at <= :processedUntil limit :size
                        """)
                .param("processedUntil", toUtc(processedUntil))
                .param("size", size)
                .query((row, rowNumber) -> new Object[] {row.getBytes("receiver_id"), row.getBytes("event_id")})
                .list();
        if (keys.isEmpty()) {
            return 0;
        }
        return jdbcClient
                .sql("delete from notification_events where (receiver_id, event_id) in (:keys)")
                .param("keys", keys)
                .update();
    }

    /** DB에는 UTC로 저장돼 있다. */
    private LocalDateTime toUtc(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
