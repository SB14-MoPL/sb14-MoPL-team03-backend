# 데이터베이스 설계 (MySQL 8.4)

- [schema.sql](./schema.sql): MySQL 8.4(InnoDB, `utf8mb4`) 기준 테이블·제약·인덱스 정의

> **참고용 문서**: 이 스키마는 설계 기준을 공유하기 위한 참고용입니다. Flyway·Liquibase 같은 마이그레이션 도구는 아직 정하지 않았습니다.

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
| `direct_messages` | 1:1 DM 메시지 및 방 내 순서(`seq`) |
| `conversation_reads` | 대화방별 회원의 마지막 읽은 메시지 위치 |
| `notifications` | 회원 알림함(대화방별 미읽음 DM 알림 1개 유지) |
| `notification_events` | 알림 중복 처리 방지 기록(7일 뒤 배치 삭제 대상) |

## 주요 규칙

- **기본 키**: 모든 `id`는 애플리케이션에서 UUIDv7로 생성해 `BINARY(16)`으로 저장합니다. 지금 `BaseEntity`는 `GenerationType.UUID`라 v7이 아니며, 엔티티를 만들기 전에 바꿔야 합니다.
- **대소문자 구분 식별자**: `playlist_items.youtube_id`, `contents.external_id`, `social_accounts.subject`는 `utf8mb4_unicode_ci`에서 대소문자만 다른 값이 중복으로 거절되는 것을 막기 위해 `utf8mb4_bin` 콜레이션을 사용합니다.
- **시각·불리언·태그**: 시각은 `DATETIME(6)`, 불리언은 `BOOLEAN`, `contents.tags`는 `JSON`을 사용합니다.
- **안 읽은 DM 알림 중복 방지**: MySQL에는 부분 인덱스가 없으므로 `notifications.unread_dm_conversation_id` 생성 열과 `uq_notifications_one_unread_dm` 유니크 키로 대화방당 미읽음 DM 알림을 1개로 제한합니다.
- **시청룸 종료 사유**: `watch_rooms.close_reason`은 `HOST_CLOSED`, `HOST_TIMEOUT`, `HOST_SIGNED_OUT`, `HOST_LOCKED`, `CONTENT_DELETED` 5개 값만 허용합니다([realtime.md](../api/realtime.md)와 동일).
- **삭제 정책**:
  - 직접 삭제한 `reviews`, `comments`는 물리 삭제합니다.
  - `contents`, `playlists`는 `deleted_at`으로 논리 삭제합니다(작품 삭제 시 리뷰·플레이리스트를 함께 숨기며, 외래 키는 기본 `RESTRICT` 동작을 유지합니다).
