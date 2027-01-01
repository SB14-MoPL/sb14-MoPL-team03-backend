# 데이터베이스 설계 (MySQL 8.4)

테이블 정의(InnoDB, `utf8mb4`)는 `src/main/resources/db/migration`의 Flyway 파일(`V1__init_schema.sql`부터)에서 관리합니다. 스키마를 바꿀 때는 이미 실행된 파일을 고치지 않고 같은 디렉터리에 새 번호의 SQL 파일을 추가합니다.

## 테이블 목록 (17개)

| 테이블 | 설명 |
|---|---|
| `users` | 회원 기본 정보, 권한(`ADMIN`/`USER`), 계정 잠금 여부 |
| `social_accounts` | Google·Kakao 소셜 로그인 연결 정보 |
| `temporary_passwords` | 3분 만료 임시 비밀번호 해시(회원당 최대 1개) |
| `follows` | 회원 간 팔로우 관계 |
| `contents` | 영화·TV 시리즈·스포츠 작품, 수집 출처, 평점 합계 및 리뷰 수 |
| `reviews` | 작품 리뷰 및 별점(1~5) |
| `playlists` | 작품별 플레이리스트 |
| `playlist_items` | 플레이리스트 내 유튜브 영상 항목 및 순서 |
| `subscriptions` | 플레이리스트 구독 관계 |
| `reactions` | 플레이리스트 좋아요·싫어요 반응 |
| `comments` | 플레이리스트 댓글 |
| `watch_rooms` | 시청룸 상태(`OPEN`/`CLOSED`) 및 종료 사유 |
| `conversations` | 1:1 DM 대화방(회원 ID 오름차순 쌍으로 유일) |
| `direct_messages` | 1:1 DM 메시지 및 순번(`seq`, 테이블 전체에서 자동 증가하며 대화방 안의 정렬에 사용) |
| `conversation_reads` | 대화방별 회원의 마지막 읽은 메시지 위치 |
| `notifications` | 회원 알림함(대화방별 미읽음 DM 알림 1개 유지) |
| `notification_events` | 알림 중복 처리 방지 기록(7일 뒤 배치 삭제 대상) |

## ERD

회원·작품·플레이리스트 영역의 테이블 관계입니다(DB 외래 키 제약은 두지 않으며, `FK` 표시는 논리적 참조 관계입니다).

```mermaid
erDiagram
    users {
        binary16 id PK
        varchar email UK
        varchar name
        varchar role
        boolean is_locked
    }
    social_accounts {
        binary16 id PK
        binary16 user_id FK
        varchar provider UK
        varchar subject UK
    }
    temporary_passwords {
        binary16 user_id PK,FK
        datetime expires_at
    }
    follows {
        binary16 id PK
        binary16 follower_id FK,UK
        binary16 followee_id FK,UK
    }
    contents {
        binary16 id PK
        bigint catalog_no UK
        varchar source UK
        varchar type UK
        varchar external_id UK
        varchar title
        bigint rating_sum
        bigint review_count
        datetime deleted_at
    }
    reviews {
        binary16 id PK
        binary16 content_id FK,UK
        binary16 author_id FK,UK
        smallint rating
        datetime deleted_at
    }
    playlists {
        binary16 id PK
        binary16 content_id FK
        binary16 owner_id FK
        varchar title
        datetime deleted_at
    }
    playlist_items {
        binary16 id PK
        binary16 playlist_id FK,UK
        varchar youtube_id UK
        bigint position UK
    }
    subscriptions {
        binary16 id PK
        binary16 playlist_id FK,UK
        binary16 user_id FK,UK
    }
    reactions {
        binary16 id PK
        binary16 playlist_id FK,UK
        binary16 user_id FK,UK
        varchar kind
    }
    comments {
        binary16 id PK
        binary16 playlist_id FK
        binary16 user_id FK
        varchar body
    }

    users ||--o{ social_accounts : "소셜 연결"
    users ||--o| temporary_passwords : "임시 비밀번호"
    users ||--o{ follows : "팔로워"
    users ||--o{ follows : "팔로잉"
    users ||--o{ reviews : "작성"
    contents ||--o{ reviews : "리뷰"
    contents ||--o{ playlists : "작품 목록"
    users ||--o{ playlists : "소유"
    playlists ||--|{ playlist_items : "영상 항목"
    playlists ||--o{ subscriptions : "구독 대상"
    users ||--o{ subscriptions : "구독자"
    playlists ||--o{ reactions : "반응 대상"
    users ||--o{ reactions : "반응자"
    playlists ||--o{ comments : "댓글 대상"
    users ||--o{ comments : "작성자"
```

시청룸·DM·알림 영역의 테이블 관계입니다(`users`, `contents`는 논리적 참조 기준이며, DB 외래 키 제약 없이 코드에서 존재와 삭제 정합성을 확인합니다).

```mermaid
erDiagram
    users {
        binary16 id PK
    }
    contents {
        binary16 id PK
    }
    watch_rooms {
        binary16 id PK
        binary16 content_id FK
        binary16 host_id FK
        varchar status
        varchar close_reason
    }
    conversations {
        binary16 id PK
        binary16 user_low FK,UK
        binary16 user_high FK,UK
        datetime last_message_at
    }
    direct_messages {
        binary16 id PK
        binary16 conversation_id FK,UK
        binary16 sender_id FK
        bigint seq UK
    }
    conversation_reads {
        binary16 conversation_id PK,FK
        binary16 user_id PK,FK
        binary16 last_read_id FK
        datetime read_at
    }
    notifications {
        binary16 id PK
        binary16 receiver_id FK,UK
        binary16 event_id UK
        binary16 conversation_id FK
        varchar kind
        datetime read_at
        binary16 unread_dm_conversation_id UK
    }
    notification_events {
        binary16 receiver_id PK,FK
        binary16 event_id PK
    }

    contents ||--o{ watch_rooms : "작품 시청룸"
    users ||--o{ watch_rooms : "방장"
    users ||--o{ conversations : "참여자 low"
    users ||--o{ conversations : "참여자 high"
    conversations ||--o{ direct_messages : "대화 메시지"
    users ||--o{ direct_messages : "발신자"
    conversations ||--o{ conversation_reads : "읽음 대상"
    users ||--o{ conversation_reads : "읽은 회원"
    direct_messages |o--o{ conversation_reads : "마지막 읽은 메시지"
    users ||--o{ notifications : "수신자"
    conversations |o--o{ notifications : "DM 대화방"
    users ||--o{ notification_events : "중복 방지 대상"
```

## 주요 규칙

- **기본 키 및 공통 부모**: 모든 `id`는 `BaseEntity`의 `@UuidGenerator(style = UuidGenerator.Style.VERSION_7)`로 애플리케이션에서 UUIDv7을 생성해 `BINARY(16)`으로 저장합니다. 엔티티는 용도에 따라 `BaseEntity`(`id`, `created_at`) 또는 `BaseUpdatableEntity`(`updated_at` 추가)를 상속하며, 논리 삭제용 부모 클래스는 두지 않고 필요한 엔티티에 `deletedAt`과 삭제 메서드를 직접 둡니다.
  - 예외: `playlist_items`는 `created_at` 대신 `added_at`을 쓰고, `temporary_passwords`, `conversation_reads`, `notification_events`는 `id`와 `created_at`이 없어 그대로 상속하면 앱 시작 시 스키마 검사에 실패합니다. `conversation_reads`는 공통 부모 없이 `conversation_id`와 `user_id`를 `@IdClass`로 묶어 기본 키로 매핑합니다. 나머지 테이블의 매핑 방법은 구현하면서 정합니다.
- **대소문자 구분 식별자**: `playlist_items.youtube_id`, `contents.external_id`, `social_accounts.subject`는 `utf8mb4_unicode_ci`에서 대소문자만 다른 값이 중복으로 거절되는 것을 막기 위해 `utf8mb4_bin` 콜레이션을 사용합니다.
- **시각·불리언·태그**: 시각은 `DATETIME(6)`, 불리언은 `BOOLEAN`, `contents.tags`는 `JSON`을 사용합니다.
- **태그 검색**: 검색은 영문 대소문자를 구분하지 않습니다. `contents.tags`는 `JSON`이라 `LIKE`나 `JSON_SEARCH`로 바로 찾으면 대소문자를 구분하므로(MySQL 8.4에서 확인), 비교할 때 구분하지 않도록 처리해야 합니다.
- **안 읽은 DM 알림 중복 방지**: MySQL에는 부분 인덱스가 없으므로 `notifications.unread_dm_conversation_id` 생성 열과 `uq_notifications_one_unread_dm` 유니크 키로 받는 회원의 대화방당 미읽음 DM 알림을 1개로 제한합니다.
- **알림 수준(`level`)**: 현재 모든 `kind`의 알림 수준이 `INFO`로 고정이라 `notifications` 테이블에 컬럼을 두지 않습니다. 나중에 수준을 나눌 때 컬럼을 추가합니다.
- **DM 당사자 검증**: 외래 키 제약을 두지 않으므로, 메시지 전송과 읽음 처리는 저장하기 전에 회원·대화방 존재 여부와 로그인한 회원이 해당 대화의 당사자인지를 서버 코드에서 확인해야 합니다.
- **시청룸 종료 사유**: `watch_rooms.close_reason`은 `HOST_CLOSED`, `HOST_TIMEOUT`, `HOST_SIGNED_OUT`, `HOST_LOCKED`, `CONTENT_DELETED` 5개 값만 허용합니다([realtime.md](../api/realtime.md)와 동일).
- **삭제 정책**:
  - 직접 삭제한 `reviews`, `comments`는 물리 삭제합니다.
  - 작품 삭제로 함께 사라지는 `reviews`는 `deleted_at`을 채워 숨깁니다.
  - `contents`, `playlists`는 `deleted_at`으로 논리 삭제합니다(외래 키 제약은 두지 않으며, 참조 대상의 존재와 작품 삭제 시 리뷰·플레이리스트·시청룸 연계 처리 등 삭제 정합성은 코드에서 확인합니다).
