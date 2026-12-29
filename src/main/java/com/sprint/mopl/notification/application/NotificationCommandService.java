package com.sprint.mopl.notification.application;

import com.sprint.mopl.notification.domain.NotificationRepository;
import com.sprint.mopl.notification.domain.ReadThrough;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationCommandService {

    private final NotificationRepository notificationRepository;
    private final Clock clock;

    /** 회원이 본 데까지 알림을 읽음으로 바꾸고, 남은 안 읽은 개수를 반환한다. */
    @Transactional
    public long readAll(UUID receiverId, String readThroughValue) {
        // 1. 어디까지 봤는지 읽는다 — 형식이 틀렸거나 다른 회원의 값이면 ReadThrough가 거절한다
        ReadThrough readThrough = ReadThrough.parse(readThroughValue, receiverId);

        // 2. 거기까지의 안 읽은 알림을 읽음으로 바꾼다 — 이미 읽은 알림은 처음 읽은 시각을 유지한다
        notificationRepository.markReadThrough(
                receiverId, readThrough.updatedAt(), readThrough.notificationId(), clock.instant());

        // 3. 그 뒤에 와서 아직 안 읽은 알림을 센다
        return notificationRepository.countByReceiverIdAndReadAtIsNull(receiverId);
    }
}
