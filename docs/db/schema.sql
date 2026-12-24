-- MySQL 8.4 (InnoDB, utf8mb4) · 설계 참고용 스키마
-- UUID(id)는 애플리케이션에서 UUIDv7로 생성해 BINARY(16)으로 저장한다.

-- 회원 · UQ email · 소셜 계정은 password_hash NULL 허용
CREATE TABLE users (
    id BINARY(16) NOT NULL PRIMARY KEY,
    email VARCHAR(254) NOT NULL,
    name VARCHAR(20) NOT NULL,
    password_hash TEXT,
    profile_image_url TEXT,
    role VARCHAR(10) NOT NULL,
    is_locked BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_users_email (email),
    CHECK (email COLLATE utf8mb4_bin = LOWER(email)),
    CHECK (role IN ('ADMIN', 'USER')),
    CHECK (CHAR_LENGTH(name) >= 2)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 소셜 연결 · UQ provider + subject
CREATE TABLE social_accounts (
    id BINARY(16) NOT NULL PRIMARY KEY,
    user_id BINARY(16) NOT NULL,
    provider VARCHAR(10) NOT NULL,
    subject VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_social_accounts_provider_subject (provider, subject),
    CONSTRAINT fk_social_accounts_user FOREIGN KEY (user_id) REFERENCES users (id),
    CHECK (provider IN ('GOOGLE', 'KAKAO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 임시 비밀번호 · 회원당 0..1 · 3분 만료
CREATE TABLE temporary_passwords (
    user_id BINARY(16) NOT NULL PRIMARY KEY,
    password_hash TEXT NOT NULL,
    issued_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_temporary_passwords_user FOREIGN KEY (user_id) REFERENCES users (id),
    CHECK (expires_at = issued_at + INTERVAL 3 MINUTE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 팔로우 · UQ follower + followee · 자기 팔로우 제외
CREATE TABLE follows (
    id BINARY(16) NOT NULL PRIMARY KEY,
    follower_id BINARY(16) NOT NULL,
    followee_id BINARY(16) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_follows_pair (follower_id, followee_id),
    KEY idx_follows_followee (followee_id),
    CONSTRAINT fk_follows_follower FOREIGN KEY (follower_id) REFERENCES users (id),
    CONSTRAINT fk_follows_followee FOREIGN KEY (followee_id) REFERENCES users (id),
    CHECK (follower_id <> followee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 작품 · UQ 출처 + 유형 + 외부 ID · 소프트 삭제 포함
CREATE TABLE contents (
    id BINARY(16) NOT NULL PRIMARY KEY,
    catalog_no BIGINT NOT NULL AUTO_INCREMENT,
    type VARCHAR(10) NOT NULL,
    source VARCHAR(20) NOT NULL,
    external_id VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    tags JSON NOT NULL,
    thumbnail_url TEXT,
    admin_edited BOOLEAN NOT NULL,
    rating_sum BIGINT NOT NULL,
    review_count BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    UNIQUE KEY uq_contents_catalog_no (catalog_no),
    UNIQUE KEY uq_contents_source_type_external_id (source, type, external_id),
    CHECK (type IN ('movie', 'tvSeries', 'sport')),
    CHECK (source IN ('ADMIN', 'TMDB', 'SPORTS_DB')),
    CHECK ((source = 'ADMIN') = (external_id IS NULL)),
    CHECK (review_count >= 0 AND rating_sum BETWEEN review_count AND 5 * review_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 리뷰 · UQ content + author · 직접 삭제 시 행 제거
CREATE TABLE reviews (
    id BINARY(16) NOT NULL PRIMARY KEY,
    content_id BINARY(16) NOT NULL,
    author_id BINARY(16) NOT NULL,
    rating SMALLINT NOT NULL,
    body VARCHAR(1000) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    UNIQUE KEY uq_reviews_content_author (content_id, author_id),
    KEY idx_reviews_content_created (content_id, created_at DESC, id),
    CONSTRAINT fk_reviews_content FOREIGN KEY (content_id) REFERENCES contents (id),
    CONSTRAINT fk_reviews_author FOREIGN KEY (author_id) REFERENCES users (id),
    CHECK (rating BETWEEN 1 AND 5),
    CHECK (CHAR_LENGTH(TRIM(body)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 플레이리스트 · 영상 1개 이상 · 작품 삭제 시 숨김
CREATE TABLE playlists (
    id BINARY(16) NOT NULL PRIMARY KEY,
    content_id BINARY(16) NOT NULL,
    owner_id BINARY(16) NOT NULL,
    title VARCHAR(50) NOT NULL,
    description VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    KEY idx_playlists_content_created (content_id, created_at DESC, id),
    KEY idx_playlists_owner_created (owner_id, created_at DESC, id),
    CONSTRAINT fk_playlists_content FOREIGN KEY (content_id) REFERENCES contents (id),
    CONSTRAINT fk_playlists_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CHECK (CHAR_LENGTH(TRIM(title)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 영상 항목 · UQ 목록 + 영상 / 목록 + 순번
CREATE TABLE playlist_items (
    id BINARY(16) NOT NULL PRIMARY KEY,
    playlist_id BINARY(16) NOT NULL,
    youtube_id VARCHAR(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    position BIGINT NOT NULL,
    title TEXT NOT NULL,
    channel TEXT NOT NULL,
    thumbnail_url TEXT NOT NULL,
    duration_sec INT NOT NULL,
    added_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_playlist_items_youtube (playlist_id, youtube_id),
    UNIQUE KEY uq_playlist_items_position (playlist_id, position),
    CONSTRAINT fk_playlist_items_playlist FOREIGN KEY (playlist_id) REFERENCES playlists (id),
    CHECK (position > 0 AND duration_sec >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 구독 · UQ playlist + user · 본인 목록 제외
CREATE TABLE subscriptions (
    id BINARY(16) NOT NULL PRIMARY KEY,
    playlist_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_subscriptions_playlist_user (playlist_id, user_id),
    KEY idx_subscriptions_user (user_id),
    CONSTRAINT fk_subscriptions_playlist FOREIGN KEY (playlist_id) REFERENCES playlists (id),
    CONSTRAINT fk_subscriptions_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 반응 · UQ playlist + user · 반응 하나
CREATE TABLE reactions (
    id BINARY(16) NOT NULL PRIMARY KEY,
    playlist_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    kind VARCHAR(10) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_reactions_playlist_user (playlist_id, user_id),
    CONSTRAINT fk_reactions_playlist FOREIGN KEY (playlist_id) REFERENCES playlists (id),
    CONSTRAINT fk_reactions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CHECK (kind IN ('LIKE', 'DISLIKE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 댓글 · 직접 삭제 시 행 제거
CREATE TABLE comments (
    id BINARY(16) NOT NULL PRIMARY KEY,
    playlist_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    body VARCHAR(500) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    KEY idx_comments_playlist_created (playlist_id, created_at DESC, id),
    CONSTRAINT fk_comments_playlist FOREIGN KEY (playlist_id) REFERENCES playlists (id),
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id),
    CHECK (CHAR_LENGTH(TRIM(body)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 시청룸 · 종료 기록 유지 · 제목 생략 가능
CREATE TABLE watch_rooms (
    id BINARY(16) NOT NULL PRIMARY KEY,
    content_id BINARY(16) NOT NULL,
    host_id BINARY(16) NOT NULL,
    title VARCHAR(100),
    status VARCHAR(10) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    closed_at DATETIME(6),
    close_reason VARCHAR(30),
    KEY idx_watch_rooms_content_created (content_id, created_at DESC, id),
    CONSTRAINT fk_watch_rooms_content FOREIGN KEY (content_id) REFERENCES contents (id),
    CONSTRAINT fk_watch_rooms_host FOREIGN KEY (host_id) REFERENCES users (id),
    CHECK (status IN ('OPEN', 'CLOSED')),
    CHECK (close_reason IN ('HOST_CLOSED', 'HOST_TIMEOUT', 'HOST_SIGNED_OUT', 'HOST_LOCKED', 'CONTENT_DELETED')),
    CHECK (
        (status = 'OPEN' AND closed_at IS NULL AND close_reason IS NULL)
        OR (status = 'CLOSED' AND closed_at IS NOT NULL AND close_reason IS NOT NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- DM 대화방 · UQ 작은 회원 ID + 큰 회원 ID
CREATE TABLE conversations (
    id BINARY(16) NOT NULL PRIMARY KEY,
    user_low BINARY(16) NOT NULL,
    user_high BINARY(16) NOT NULL,
    last_message_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_conversations_users (user_low, user_high),
    CONSTRAINT fk_conversations_user_low FOREIGN KEY (user_low) REFERENCES users (id),
    CONSTRAINT fk_conversations_user_high FOREIGN KEY (user_high) REFERENCES users (id),
    CHECK (user_low < user_high)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 쪽지 · seq로 순서 고정
CREATE TABLE direct_messages (
    id BINARY(16) NOT NULL PRIMARY KEY,
    conversation_id BINARY(16) NOT NULL,
    sender_id BINARY(16) NOT NULL,
    seq BIGINT NOT NULL AUTO_INCREMENT,
    body VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_direct_messages_seq (seq),
    UNIQUE KEY uq_direct_messages_conversation_id (conversation_id, id),
    KEY idx_direct_messages_thread (conversation_id, seq DESC),
    CONSTRAINT fk_direct_messages_conversation FOREIGN KEY (conversation_id) REFERENCES conversations (id),
    CONSTRAINT fk_direct_messages_sender FOREIGN KEY (sender_id) REFERENCES users (id),
    CHECK (CHAR_LENGTH(TRIM(body)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- DM 읽음 위치 · PK conversation + user · 같은 방 메시지
CREATE TABLE conversation_reads (
    conversation_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    last_read_id BINARY(16),
    read_at DATETIME(6),
    PRIMARY KEY (conversation_id, user_id),
    CONSTRAINT fk_conversation_reads_conversation FOREIGN KEY (conversation_id) REFERENCES conversations (id),
    CONSTRAINT fk_conversation_reads_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_conversation_reads_message FOREIGN KEY (conversation_id, last_read_id)
        REFERENCES direct_messages (conversation_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 알림 · UQ 수신자 + 사건 · 대화별 미읽음 DM 알림 하나만 허용
CREATE TABLE notifications (
    id BINARY(16) NOT NULL PRIMARY KEY,
    receiver_id BINARY(16) NOT NULL,
    event_id BINARY(16) NOT NULL,
    conversation_id BINARY(16),
    kind VARCHAR(30) NOT NULL,
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    read_at DATETIME(6),
    unread_dm_conversation_id BINARY(16) GENERATED ALWAYS AS (
        IF(kind = 'DM' AND read_at IS NULL, conversation_id, NULL)
    ) STORED,
    UNIQUE KEY uq_notifications_receiver_event (receiver_id, event_id),
    UNIQUE KEY uq_notifications_one_unread_dm (receiver_id, unread_dm_conversation_id),
    KEY idx_notifications_inbox (receiver_id, updated_at DESC, id),
    CONSTRAINT fk_notifications_receiver FOREIGN KEY (receiver_id) REFERENCES users (id),
    CONSTRAINT fk_notifications_conversation FOREIGN KEY (conversation_id) REFERENCES conversations (id),
    CHECK ((kind = 'DM') = (conversation_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 알림 중복 방지 · 7일 뒤 배치 삭제 대상
CREATE TABLE notification_events (
    receiver_id BINARY(16) NOT NULL,
    event_id BINARY(16) NOT NULL,
    processed_at DATETIME(6) NOT NULL,
    PRIMARY KEY (receiver_id, event_id),
    CONSTRAINT fk_notification_events_receiver FOREIGN KEY (receiver_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
