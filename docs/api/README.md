# API 명세 (MoPL v4)

이 디렉터리는 모두의 플리 백엔드 API의 기준본을 관리합니다.

- [openapi.json](./openapi.json): REST API 계약 기준본 (OpenAPI 3.x, 50개 경로 / 67개 오퍼레이션)
- [realtime.md](./realtime.md): WebSocket(STOMP) 및 SSE 실시간 통신 규약

## 보는 법

- `openapi.json`을 IDE의 OpenAPI 플러그인이나 Swagger Editor/UI로 열어 엔드포인트, 요청/응답 스키마, 보안 설정을 확인합니다.
- 백엔드 앱을 실행하면 `http://localhost:8080/swagger-ui.html`에서 지금까지 구현한 `/api/**`를 볼 수 있습니다. 코드에서 만든 명세이므로 계약의 기준은 `openapi.json`입니다.

## 수정 순서

1. API 계약을 바꿀 때는 백엔드 저장소의 `docs/api/openapi.json`을 먼저 수정합니다.
2. 변경이 확정되면 프론트엔드 저장소(`SB14-MoPL/sb14-MoPL-team03-frontend`)가 기준본을 가져가 TypeScript 타입을 재생성합니다.

## 공통 형식

### 오류 응답 (`ErrorResponse`)

```json
{
  "exceptionName": "MoplException",
  "message": "사용자를 찾을 수 없습니다.",
  "details": {}
}
```

### 커서 페이지네이션

- **요청 파라미터**: `cursor`, `idAfter`, `limit`(필수), `sortDirection`(필수, `ASCENDING` | `DESCENDING`)
- **응답 필드**: `data`, `nextCursor`, `nextIdAfter`, `hasNext`, `totalCount`, `sortBy`, `sortDirection`
  - 알림 목록(`GET /api/notifications`)은 `unreadCount`, `readThrough` 필드를 추가로 포함합니다.

### 인증 및 보안

- 액세스 토큰은 `Authorization: Bearer <token>` 헤더로 전달합니다.
- 리프레시 토큰 쿠키 이름은 `REFRESH_TOKEN`입니다.
- 상태 변경 요청에는 `CsrfToken` 보안 항목(`X-XSRF-TOKEN` 헤더)을 적용합니다.

## 코드잇 원본 Swagger와 다른 점

### 확정 사항

| 대상 | MoPL v4 기준 | 원본 Swagger |
|---|---|---|
| `GET /api/playlists` | 작품별로 묶은 목록 반환 | 플레이리스트 단일 목록 |
| `POST /api/auth/reset-password` | `202` 응답 및 `retryAfterSeconds` 반환 | 본문 없는 `204` |
| `GET /api/follows/followed-by-me` | 관계가 없으면 `null` 반환 | 없으면 `404` |
| `GET /api/conversations/with` | 대화가 없으면 `null` 반환 | 없으면 `404` |

### 기타 변경 및 제외 사항

- **로그인**: 요청은 `application/x-www-form-urlencoded`, 응답은 `JwtDto`에 `temporaryPasswordUsed` 필드를 포함합니다.
- **DTO 필드 조정**:
  - `UserDto`: `isLocked` 대신 `locked` 사용(잠금 요청 본문 동일).
  - `UserProfileDto`: 다른 회원도 조회하므로 `email` 제외(`UserDto`, `JwtDto`, 관리자 목록에는 포함).
  - `ConversationDto`: 원본 철자(`lastestMessage`) 유지.
  - `ContentDto`: `averageRating`은 null이 아닌 숫자(리뷰 없으면 `0`).
  - `ContentDetailDto`: 로그인 사용자의 리뷰를 담는 `myReview` 추가(없으면 `null`).
  - `WatchingSessionDto`: `roomId` 추가(참여 중이 아니면 `WatchingSessionDto` 자체가 `null`).
- **정렬 및 검색**:
  - 작품 정렬은 `createdAt`, `rate`를 지원합니다(`watcherCount` 제외).
  - 플레이리스트 정렬은 `updatedAt`, `likes`를 지원하며 작품별 목록에는 `relevance`를 추가합니다(`subscribeCount` 제외).
  - 검색어 `keywordLike`는 최대 50자입니다.
- **v4에서 제외한 원본 API**:
  - `POST`, `DELETE /api/playlists/{playlistId}/contents/{contentId}`
  - `GET /api/contents/{contentId}/watching-sessions`
  - `DELETE /api/notifications/{notificationId}`
