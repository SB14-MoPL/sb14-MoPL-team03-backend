package com.sprint.mopl.watch.domain;

import com.sprint.mopl.global.common.BaseEntity;
import com.sprint.mopl.global.exception.MoplException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "watch_rooms")
public class WatchRoom extends BaseEntity {

    @Column(nullable = false, updatable = false)
    UUID contentId;

    @Column(nullable = false, updatable = false)
    UUID hostId;

    @Column(length = 100)
    String title;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    WatchRoomStatus status;

    Instant closedAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 30)
    CloseReason closeReason;

    private WatchRoom(UUID contentId, UUID hostId, String title) {
        this.contentId = contentId;
        this.hostId = hostId;
        this.title = title;
        this.status = WatchRoomStatus.OPEN;
    }

    public static WatchRoom create(UUID contentId, UUID hostId, String title) {
        return new WatchRoom(contentId, hostId, title);
    }

    public boolean isClosed() {
        return status == WatchRoomStatus.CLOSED;
    }

    public void close(CloseReason reason, Instant closedAt) {
        validateOpen();
        this.status = WatchRoomStatus.CLOSED;
        this.closeReason = reason;
        this.closedAt = closedAt;
    }

    private void validateOpen() {
        if (isClosed()) throw new MoplException(WatchErrorCode.ROOM_CLOSED);
    }
}
