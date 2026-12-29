# 실시간 통신 규약 (STOMP · SSE)

시청룸, 공개 채팅, 1:1 DM, 알림의 실시간 송수신 계약입니다. 저장소 내 Redis 키 구조는 [아키텍처 문서](../architecture.md)를 참고합니다.

## 연결 순서

방 개설·입장부터 재생 제어와 방장 단절 복구까지의 흐름입니다.

```mermaid
sequenceDiagram
    participant Host as 방장
    participant Guest as 참여자
    participant Server as 서버

    Host->>Server: /ws STOMP CONNECT (Authorization: Bearer)
    Host->>Server: SUBSCRIBE /user/queue/room-control
    Host->>Server: SEND /pub/connections/identify {}
    Server-->>Host: CONNECTED (connectionId)

    Host->>Server: POST /api/rooms (connectionId)
    Server-->>Host: Admission (방장 자동 참여)

    Host->>Server: SUBSCRIBE /sub/rooms/{roomId}/events, chat (receipt)
    Server-->>Host: RECEIPT

    Host->>Server: GET /api/rooms/{roomId}
    Server-->>Host: RoomState (version)

    Note over Guest,Server: 참여자도 /ws 연결 · room-control 구독 · identify는 방장과 동일

    Guest->>Server: POST /api/rooms/{roomId}/members (connectionId)
    Server-->>Guest: Admission

    Guest->>Server: SUBSCRIBE /sub/rooms/{roomId}/events, chat (receipt)
    Server-->>Guest: RECEIPT

    Guest->>Server: GET /api/rooms/{roomId}
    Server-->>Guest: RoomState (version)

    Host->>Server: SEND /pub/rooms/{roomId}/playback (Command)
    Server-->>Host: PLAYBACK
    Server-->>Guest: PLAYBACK

    Host--xServer: 연결 단절
    Server-->>Guest: HOST_AWAY (30초 대기)

    alt 30초 이내 방장 복귀
        Host->>Server: 재연결 및 복귀
        Server-->>Host: HOST_BACK
        Server-->>Guest: HOST_BACK
    else 30초 초과
        Server-->>Guest: CLOSED (HOST_TIMEOUT)
    end
```

- WebSocket(STOMP) 접속 주소는 `/ws`입니다.
- `CONNECT` 프레임의 `Authorization` 헤더에 `Bearer <token>`을 보내고, 서버는 활성 로그인 세션으로 회원을 검증합니다.
- `POST /api/rooms`, `POST /api/rooms/{roomId}/members` 요청에 `connectionId`를 담고, 서버는 세션과 연결 소유자를 확인합니다.
- `connectionId`는 탭·창마다 다르게 발급됩니다. `CONNECTED` 응답은 같은 회원의 다른 창에는 보내지 않고 `identify`를 보낸 창에만 보냅니다.
- 방 상태를 조회한 뒤 도착한 이벤트 중 현재 `version`보다 큰 것만 순서대로 반영하며, `version > state.version + 1`이면 방 상태를 다시 조회합니다. 방 채팅은 이력 복구 대상에서 제외합니다.
- **구독 완료 신호 (확정)**: 클라이언트가 `SUBSCRIBE` 프레임에 `receipt` 헤더를 보내면 서버가 구독 등록 후 STOMP `RECEIPT` 프레임으로 응답합니다. 프론트는 아직 쓰지 않으며, Spring 기본 심플 브로커가 `RECEIPT`를 자동으로 응답하는지는 구현 시 확인합니다.

## 채널 표

| 기능 | 보내는 곳 (입력) | 받는 곳 (출력) | 비고 |
|---|---|---|---|
| 연결 식별 | `/pub/connections/identify`<br>`{}` | `/user/queue/room-control`<br>`{type: "CONNECTED", connectionId}` | 창별 고유 연결 ID 발급 |
| 유형별 공개 채팅 | `/pub/public-chats/{type}`<br>`{content}` (1~500자) | `/sub/public-chats/{type}`<br>`ChatMessage` | `type`: `movie`, `tvSeries`, `sport`. HTTP 이력과 ID로 중복 제거 |
| 방 채팅 | `/pub/rooms/{roomId}/chat`<br>`{content}` (1~500자) | `/sub/rooms/{roomId}/chat`<br>`ChatMessage` | 참여 연결만 송수신, 저장 없음 |
| 재생 제어 | `/pub/rooms/{roomId}/playback`<br>`Command` | `/sub/rooms/{roomId}/events`<br>`PLAYBACK` | 방장만 전송. 현재 참여 ID 및 버전 검증 |
| 방 변경 이벤트 | HTTP(개설·입장·퇴장·목록 변경·종료)<br>또는 서버 단절 감지 | `/sub/rooms/{roomId}/events`<br>`RoomEvent` | 방 상태 동기화 |
| 1:1 DM | `/pub/conversations/{conversationId}/direct-messages`<br>`{content}` (1~500자) | `/sub/conversations/{conversationId}/direct-messages`<br>`DirectMessageDto` | 대화 당사자만 송수신. 첫 메시지·방 생성은 HTTP |
| 개인 오류 | 실패한 명령에 대한 회신 | `/user/queue/room-control`<br>`{commandId, code, message, version}` | 거절 시 방 상태 유지 |

## 방 이벤트 (`RoomEvent`)

DB 상태(`watch_rooms.status`: `OPEN`, `CLOSED`)와 `OPEN` 중 실시간 방장 상태(`Room.hostWaiting`, `RoomState.returnDeadline`)의 전이입니다.

```mermaid
stateDiagram-v2
    [*] --> OPEN: 방 개설
    state OPEN {
        state "방장 연결됨" as Connected
        state "방장 대기" as Waiting
        [*] --> Connected
        Connected --> Waiting: 방장 연결 단절 (HOST_AWAY)
        Waiting --> Connected: 30초 이내 복귀 (HOST_BACK)
    }
    OPEN --> CLOSED: 즉시 종료 (HOST_CLOSED, HOST_SIGNED_OUT, HOST_LOCKED, CONTENT_DELETED)
    Waiting --> CLOSED: 30초 만료 (HOST_TIMEOUT)
    CLOSED --> [*]
```

- 대기 중인 방장이 다시 로그인하는 경우는 즉시 종료하지 않고 30초 유예를 유지합니다.

`/sub/rooms/{roomId}/events`로 전달되는 모든 이벤트는 공통 필드 `roomId`, `version`, `type`, `payload`를 가집니다.

| `type` | `payload` 필드 | 추가 필드 | 설명 |
|---|---|---|---|
| `MEMBERS` | `Member[]` | - | 현재 방 참여자 전체 목록 |
| `QUEUE` | `{ queue: Item[], playback: Playback }` | - | 재생목록과 재생 상태 변경 |
| `PLAYBACK` | `Playback` | `commandId?` | 재생 위치·상태 변경 |
| `HOST_AWAY` | `RoomState` | - | 방장 단절로 30초 대기 전환 |
| `HOST_BACK` | `RoomState` | - | 대기 중인 방장 복귀 |
| `CLOSED` | `{ reason: string, closedAt: string }` | - | 시청룸 종료 |

### `CLOSED.reason` 값

DB `watch_rooms.close_reason` 컬럼과 같은 값을 사용합니다.

| 값 | 의미 |
|---|---|
| `HOST_CLOSED` | 방장이 나가거나 방을 종료함 |
| `HOST_TIMEOUT` | 방장이 연결이 끊긴 뒤 30초 안에 돌아오지 않음 |
| `HOST_SIGNED_OUT` | 방장 로그아웃, 다른 기기 로그인, 권한 변경 |
| `HOST_LOCKED` | 방장 계정 잠김 |
| `CONTENT_DELETED` | 연결된 작품이 삭제됨 |

## 재생 명령 (`Command`)

- `SELECT` (`itemId`): 해당 영상을 정지 상태로 준비합니다.
- `PREVIOUS`, `NEXT`: 이전·다음 영상을 정지 상태로 준비합니다.
- `PLAY`, `PAUSE`, `RESUME`: 현재 영상을 재생·일시정지·재개합니다.
- `SEEK` (`positionMs`): 절대 위치(ms)로 이동합니다(±10초 이동 포함).
- `ENDED`: 빈 플레이어로 전환하며 방은 유지합니다.

재생 중 클라이언트 기준 위치는 `positionMs + (서버의 현재 시각 - changedAt)`으로 계산하되 영상 길이를 넘지 않으며, 정지·대기 중에는 고정합니다. `serverTime`은 이벤트를 보낸 때의 서버 시각이며 클라이언트가 자기 시계와의 차이를 구하는 데 씁니다. 오차가 3초를 넘으면 보정하며 초기 점검 주기는 5초입니다.

### 방 상태 예시

아래 값은 예시이며, Redis 키 구조와 필드 기준은 [아키텍처 문서](../architecture.md#redis-키-표)를 따릅니다.

| 키 | 예시 값 | 설명 |
|---|---|---|
| `members:{roomId}` | 우디(방장, 연결됨)<br>버즈(참여자, 연결됨) | 방에 참여 중인 회원 목록 |
| `playback:{roomId}` | 영상 순서 `[1번, 2번, 3번]`, 선택 항목 `2번`, 상태 `PLAYING`, 위치 `42000ms`, 기준 시각 `20:00:00`, 버전 `18` | 현재 방의 재생 상태 사본 |
| `host-wait:{roomId}` | 이전 재생 상태 `PLAYING`, 멈춘 위치 `62000ms`, 복귀 기한 `20:00:50` | `20:00:20`에 방장 연결이 끊겨 30초 대기 중일 때 |

- 참여 ID, 연결 ID 같은 식별자는 예시에서 뺐습니다.
- 계산 예시: `20:00:20`의 재생 위치 = `42초 + 20초` = `62초` (`62000ms`)

## 오류 코드 (`/user/queue/room-control`)

| 코드 | 의미 |
|---|---|
| `NOT_HOST` | 방장이 아닌 사용자가 재생 명령을 보냄 |
| `STALE_VERSION` | `expectedVersion`이 현재 방 버전과 다름 |
| `NOT_MEMBER` | 해당 방에 참여 중이 아님 |
| `ROOM_CLOSED` | 이미 종료된 방임 |
| `INVALID_PAYLOAD` | 명령 형식이 잘못됨 |

## SSE (`GET /api/sse`)

- `Authorization: Bearer <token>` 헤더를 보내야 하므로 브라우저 `EventSource` 대신 `fetch` 스트림으로 읽습니다.
- 알림(`notifications`) 이벤트의 SSE `id`는 `NotificationDto.eventId`(UUID)와 같은 값이며, 중복 제거에 이 값을 씁니다. 연결이 끊긴 사이의 이벤트를 `Last-Event-ID`로 다시 보낼지는 구현하면서 정합니다.
- 같은 `id`의 SSE 이벤트는 클라이언트에서 한 번만 처리합니다.
- `direct-messages` 이벤트에도 다른 이벤트와 겹치지 않는 `id`를 넣습니다. 비우면 클라이언트가 바로 앞 이벤트의 `id`로 읽어 중복으로 버립니다.

| 이벤트 이름 (`event`) | 데이터 (`data`) | 설명 |
|---|---|---|
| `notifications` | `NotificationDto` | 새 알림 전달 |
| `direct-messages` | `DirectMessageDto` | 닫힌 대화방의 새 DM 전달(열린 대화방은 STOMP로만 전달) |

## JSON 예시

### 재생 명령 및 `PLAYBACK` 이벤트

```json
// → /pub/rooms/{roomId}/playback
{
  "commandId": "16ba1700-6e61-4c6d-bceb-c02426085ac6",
  "expectedVersion": 17,
  "action": "SEEK",
  "positionMs": 42000
}

// ← /sub/rooms/{roomId}/events
{
  "type": "PLAYBACK",
  "roomId": "57a1ed93-e789-471b-95e6-d221ae09a8bf",
  "version": 18,
  "commandId": "16ba1700-6e61-4c6d-bceb-c02426085ac6",
  "payload": {
    "itemId": "8f901c82-ba7f-4ce1-9475-bfa9e407c799",
    "state": "PLAYING",
    "positionMs": 42000,
    "changedAt": "2026-12-23T08:00:00Z",
    "serverTime": "2026-12-23T08:00:00Z"
  }
}
```

### `QUEUE` 이벤트

```json
{
  "type": "QUEUE",
  "roomId": "57a1ed93-e789-471b-95e6-d221ae09a8bf",
  "version": 19,
  "payload": {
    "queue": [
      {
        "id": "8f901c82-ba7f-4ce1-9475-bfa9e407c799",
        "position": 1,
        "video": {
          "youtubeVideoId": "dQw4w9WgXcQ",
          "title": "예고편",
          "channel": "MoPL",
          "thumbnailUrl": "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg",
          "durationSeconds": 120
        }
      }
    ],
    "playback": {
      "itemId": "8f901c82-ba7f-4ce1-9475-bfa9e407c799",
      "state": "PAUSED",
      "positionMs": 0,
      "changedAt": "2026-12-23T08:01:00Z",
      "serverTime": "2026-12-23T08:01:00Z"
    }
  }
}
```

### `CLOSED` 이벤트 및 개인 오류

```json
// ← /sub/rooms/{roomId}/events
{
  "type": "CLOSED",
  "roomId": "57a1ed93-e789-471b-95e6-d221ae09a8bf",
  "version": 20,
  "payload": {
    "reason": "HOST_TIMEOUT",
    "closedAt": "2026-12-23T08:05:30Z"
  }
}

// ← /user/queue/room-control
{
  "commandId": "16ba1700-6e61-4c6d-bceb-c02426085ac6",
  "code": "STALE_VERSION",
  "message": "방 상태 버전이 일치하지 않습니다.",
  "version": 20
}
```
