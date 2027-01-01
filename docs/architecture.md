# 백엔드 아키텍처 (MoPL)

패키지 루트는 `com.sprint.mopl`입니다.

## 전체 구성

요청 하나가 브라우저에서 저장소까지 지나가는 길입니다.

```mermaid
flowchart LR
    Browser["브라우저<br/>(React 화면<br/>유튜브 플레이어)"]
    Nginx["Nginx"]:::adv
    YT["유튜브"]

    subgraph Backend["백엔드 (Spring Boot)"]
        direction TB
        App1["서버 1"]
        App2["서버 2"]:::adv
        App1 <-.->|"8 전달 (미정)"| App2
    end

    subgraph Data["데이터"]
        direction TB
        MySQL[("MySQL")]
        Redis[("Redis")]
        Kafka["Kafka"]:::adv
        ES["Elasticsearch"]:::adv
    end

    subgraph External["외부 서비스"]
        direction TB
        Catalog["TMDB · The Sports DB<br/>(자정 수집)"]
        Mail["메일 (임시 비밀번호)"]
        OAuth["Google · Kakao<br/>(소셜 로그인)"]:::adv
        ImgStorage["이미지 저장소<br/>(로컬 폴더, 운영은 S3 예정)"]
    end

    Browser <-->|"1 HTTP · 2 WS /ws"| Nginx
    Nginx -.->|"3 SSE 알림"| Browser
    Nginx <-->|"1 · 2"| App1
    Nginx -.->|"1 · 2"| App2
    App1 -.->|"3 SSE"| Nginx

    App1 -->|"4 저장·조회"| MySQL
    App1 <-->|"5 세션·방·공개 채팅"| Redis
    App1 -->|"6 이벤트"| Kafka
    Kafka -.->|"알림 저장"| App1
    App1 -->|"7 검색·색인"| ES

    App1 -->|"9 필요할 때만 호출"| External
    App1 -->|"링크 확인"| YT
    Browser -->|"10 영상 재생"| YT

    classDef adv stroke-dasharray: 6 4
```

| 구간 | 역할 |
|---|---|
| `1` HTTP 요청 | 브라우저가 Nginx를 거쳐 Spring Boot 서버로 API 요청을 보냅니다. |
| `2` WebSocket `/ws` | STOMP 양방향 연결로 시청룸 제어·방 채팅·공개 채팅·DM을 주고받습니다. |
| `3` SSE 알림 | 서버가 `/api/sse`로 알림과 닫힌 대화의 새 DM을 브라우저에 보냅니다. |
| `4` MySQL | 회원, 작품, 리뷰, 플레이리스트, 방 기록, DM, 알림 등 오래 남길 데이터를 저장·조회합니다. |
| `5` Redis | 로그인 세션, 재요청 제한, 시청룸 참여·재생 사본·방장 복귀 대기, 공개 채팅을 저장합니다. |
| `6` Kafka | 도메인 이벤트를 발행하고 알림 소비자가 받아 DB 저장 및 SSE 전송을 처리합니다. |
| `7` Elasticsearch | 작품 검색 조회와 색인 갱신을 처리합니다. |
| `8` 서버 1 ↔ 서버 2 | 서버가 2대 이상일 때 실시간 상태·메시지를 전달합니다(전달 방식 미정). |
| `9` 외부 서비스 | 필요할 때만 메일, 작품 수집(TMDB·The Sports DB), 소셜 로그인, 이미지 저장소를 호출합니다. |
| `10` 유튜브 | 브라우저가 영상을 직접 재생하며 서버를 거치지 않고, 서버는 링크 확인만 합니다. |

- 점선 테두리 상자(`Nginx`, `서버 2`, `Kafka`, `Elasticsearch`, `Google · Kakao`)는 심화 기능으로 현재 기본 구성에는 아직 없습니다. Redis는 기본 구성에 포함되어 있으며, 로컬과 테스트에서는 운영에서 쓸 ElastiCache와 맞추려고 `redis:7.2`를 씁니다.
- 이미지는 `global.storage`의 `ImageService`로 올립니다. 로컬과 테스트는 서버 폴더에 저장하고, 운영은 서버가 2대 이상이 될 수 있어 S3를 씁니다. S3 구현은 [#65](https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/65)에서 추가하며, 그 전에는 `prod` 프로필로 앱이 뜨지 않습니다.
- 이미지를 바꾸는 서비스는 `@Transactional` 안에서 `ImageReplacedEvent(이전 주소)`를 발행합니다. 커밋된 뒤 이전 파일을 지우며, 트랜잭션 밖에서 발행하면 지워지지 않습니다.

## 모듈 구성 (7개)

| 모듈 | 역할 |
|---|---|
| `user` | 회원 정보, 프로필, 권한, 계정 잠금, 로그인 세션, JWT·리프레시 토큰, 소셜 로그인, 임시 비밀번호 관리<br>회원·로그인 세션·임시 비밀번호는 같은 모듈 안의 서로 다른 애그리거트 3개 |
| `content` | 영화·TV 시리즈·스포츠 작품 등록·수집·검색·평점 집계, 작품 리뷰 및 별점 작성·수정·삭제<br>작품과 리뷰는 같은 모듈 안의 서로 다른 애그리거트 2개 |
| `playlist` | 플레이리스트, 영상 항목, 구독, 반응, 댓글 |
| `watch` | 시청룸 개설·참여·재생 동기화·방 채팅 |
| `chat` | 1:1 대화방, 쪽지 송수신, 읽음 위치 관리, 유형별 공개 채팅 |
| `follow` | 회원 간 팔로우 관계 및 팔로워·팔로우 수 조회 |
| `notification` | 알림 생성·조회·읽음 처리·중복 방지 및 SSE 전달 |

## 모듈 내부 구조 및 의존 방향

각 모듈은 아래 4개 계층 중 필요한 패키지만 생성합니다.

- `api/`: 다른 모듈에 공개하는 포트 인터페이스(`api/port/`의 `~CommandPort`, `~QueryPort`), 공개 DTO(`~Summary`), 도메인 이벤트(`api/event/`)
- `adapter/web/`: REST 컨트롤러, STOMP·SSE 컨트롤러, 요청·응답 DTO(`~Request`, `~Response`)
- `adapter/listener/`: 다른 모듈 이벤트를 구독하는 리스너
- `adapter/batch/`: 배치 작업 설정과 정해진 시각에 실행하는 스케줄러. 대량 삭제처럼 저장소만 쓰는 작업은 `adapter/infra`를 바로 쓸 수 있습니다.
- `adapter/infra/`: 조회 전용 리포지터리(`~QueryRepository`), Redis 저장소, 외부 API 연동
- `application/`: 유스케이스 서비스(`~CommandService`, `~QueryService`, 조율용 `~ApplicationService`), 커맨드(`~Command`), 조회 결과 DTO(`application/dto/`의 `~View`)
- `domain/`: 애그리거트 루트·내부 엔티티·값 객체, 쓰기 JPA 저장소(`~Repository`), 모듈 에러 코드(`~ErrorCode`)

### 의존 방향

모듈 간 경계(`api`·`api/port`·`api/event`만 참조)와 `global` 비의존 규칙입니다.

```mermaid
flowchart TB
    subgraph ModA["모듈 A"]
        A["내부 코드"]
    end

    subgraph ModB["모듈 B"]
        B_API["api · api/port · api/event"]
        B_INT["내부 (application, domain, adapter)"]
    end

    A -->|"참조 가능"| B_API
    A -.->|"참조 금지"| B_INT

    ModA -->|"공통 기반 사용"| Global["global (도메인 패키지 의존 금지)"]
    ModB -->|"공통 기반 사용"| Global
```

모듈 내부 계층의 의존 방향입니다.

```mermaid
flowchart LR
    Web["adapter/web"] --> App["application"]
    Listener["adapter/listener"] --> App
    Batch["adapter/batch"] --> App
    Infra["adapter/infra"] --> App
    Batch --> Infra
    App --> Domain["domain"]
    App --> Api["api · api/port · api/event"]
    App -.->|"조회용"| Infra
    Domain -.->|"이벤트 발행"| Api
    Infra -.->|"~View 반환"| AppDto["application/dto"]
```

- 모듈 내부: `adapter` → `application` → `domain` (`adapter/infra`는 `application/dto`의 `~View`를 반환할 수 있습니다.) `application`은 조회용 `adapter/infra`(`~QueryRepository`)를 직접 쓸 수 있고, `domain`은 자기 모듈의 `api/event`에 있는 이벤트를 발행할 수 있습니다.
- 모듈 간: 다른 모듈은 대상 모듈의 `api`, `api/port`, `api/event`만 참조합니다(아래 조회용 조인 예외 제외).
- 애그리거트 간 참조: 같은 모듈 안의 애그리거트끼리는 객체로 직접 참조할 수 있고(예: `content` 모듈의 `Review` → `Content`), 다른 모듈의 애그리거트는 객체로 참조하지 않고 ID로 가집니다.
- 조회용 조인 예외: 읽기 전용 조회(`~QueryRepository`)는 다른 모듈의 테이블을 조인할 수 있으며 모듈 경계 검사와 순환 검사 대상에서 뺍니다(쓰기 코드에는 적용하지 않습니다. `ArchitectureTest`는 `~QueryRepository`가 다른 모듈의 QueryDSL Q클래스를 쓰는 것만 예외로 둡니다. 예: 대화방 목록의 상대 이름).
- 외래 키 미사용: DB 외래 키 제약은 두지 않으며, 참조 대상의 존재와 삭제 정합성은 애플리케이션 코드에서 확인합니다.
- 작품 삭제 처리: 작품을 삭제하면 `Content` 엔티티가 `ContentDeletedEvent`를 발행하고 `playlist`와 `watch`가 `adapter/listener/`에서 받아 처리합니다. 리뷰는 같은 `content` 모듈 안에 있어 직접 숨기며, `content`가 `playlist`와 `watch`를 부르지 않으므로 작품 삭제 때문에 순환 의존이 생기지는 않습니다. 작품 목록에 보여줄 시청 인원을 조회하는 방법은 구현하면서 정합니다([도메인 문서 안내](./domain/README.md#여러-모듈이-함께-정할-것)).
- `global`: 도메인 패키지에 의존하지 않으며, 최상위 패키지 간 순환 의존은 조회용 조인(`~QueryRepository`) 예외를 제외하고 허용하지 않습니다(`ArchitectureTest`로 검증).

## 네이밍 규칙

| 대상 | 규칙 | 예시 |
|---|---|---|
| 모듈·패키지 | 단수 소문자 | `playlist`, `content` |
| 공개 인터페이스 | `~CommandPort`(변경), `~QueryPort`(조회)<br>`api/port/` 위치, `application` 서비스가 구현 | `PlaylistCommandPort`<br>`PlaylistQueryPort` |
| 공개 DTO | `~Summary` | `PlaylistSummary` |
| 도메인 이벤트 | 과거형 + `Event` | `PlaylistCreatedEvent` |
| 서비스 | 쓰기 `~CommandService`, 읽기 `~QueryService` (서비스마다 인터페이스를 만들지 않으며, 다른 모듈에 공개하는 기능만 Port를 구현)<br>타 모듈·외부 API 조율 시 `~ApplicationService` | `PlaylistCommandService`<br>`PlaylistQueryService`<br>`PlaylistApplicationService` |
| 커맨드 | `application/command/` 아래 `~Command` | `CreatePlaylistCommand` |
| 저장소 | 쓰기 JPA `~Repository`, 읽기 전용 `~QueryRepository` | `PlaylistRepository`, `PlaylistQueryRepository` |
| 웹 DTO | `~Request`, `~Response` | `PlaylistCreateRequest`, `PlaylistResponse` |
| infra 조회 DTO | `application/dto/` 아래 `~View` | `PlaylistItemView` |
| 예외 | `global.exception.MoplException` + `global.exception.ErrorCode` 구현체 | `MoplException`, `PlaylistErrorCode` |
| 엔티티 생성·변경 | 정적 팩토리 `create(...)`, 상태 변경은 엔티티 메서드 | `Playlist.create(...)`, `playlist.addItem(...)` |

## 예시 패키지 트리 (`playlist`)

```text
src/main/java/com/sprint/mopl/
├── global/
│   ├── config/                         # WebSocketBrokerConfig, SseEmitterManager 등
│   └── exception/
│       ├── MoplException.java
│       └── ErrorCode.java
└── playlist/
    ├── api/
    │   ├── port/
    │   │   ├── PlaylistCommandPort.java
    │   │   └── PlaylistQueryPort.java
    │   ├── PlaylistSummary.java
    │   └── event/
    │       └── PlaylistCreatedEvent.java
    ├── adapter/
    │   ├── web/
    │   │   ├── PlaylistController.java
    │   │   └── dto/
    │   │       ├── PlaylistCreateRequest.java
    │   │       └── PlaylistResponse.java
    │   ├── listener/
    │   │   └── ContentDeletedListener.java
    │   └── infra/
    │       └── PlaylistQueryRepository.java
    ├── application/
    │   ├── PlaylistApplicationService.java
    │   ├── PlaylistCommandService.java
    │   ├── PlaylistQueryService.java
    │   ├── command/
    │   │   └── CreatePlaylistCommand.java
    │   └── dto/
    │       └── PlaylistItemView.java
    └── domain/
        ├── Playlist.java
        ├── PlaylistItem.java
        ├── PlaylistSubscription.java
        ├── PlaylistRepository.java
        └── PlaylistErrorCode.java
```

## 저장 위치 (MySQL / Redis)

| 저장소 | 대상 데이터 |
|---|---|
| MySQL | 회원, 소셜 계정, 임시 비밀번호, 팔로우, 작품, 리뷰, 플레이리스트(항목·구독·반응·댓글), 시청룸 메타, DM 대화방·쪽지·읽음 위치, 알림 및 중복 방지 기록 |
| Redis | 로그인 세션, 비밀번호 재요청 제한, 시청룸 참여·프레즌스, 재생 사본, 방장 복귀 대기, 유형별 공개 채팅 |
| 미저장 | 방 채팅(입장 후 실시간 전달만 수행) |

### Redis 키 표

키 이름은 `global.common.RedisKeys`에서만 만듭니다. 키를 추가하거나 바꾸면 이 표와 `RedisKeys`를 함께 고칩니다.

| 사용처 | 키 | 저장 필드 | 규칙 |
|---|---|---|---|
| 로그인 세션 | `session:{userId}` | 세션 ID, 토큰 버전, 갱신 토큰 해시, 만료 시각 | 회원당 1개. 재로그인·잠금·권한 변경 시 이전 연결 종료 |
| 재요청 제한 | `reset:{emailKey}` | 정규화 이메일 HMAC, 남은 시간 | 모든 요청자에 180초 적용 |
| 방 참여 | `presence:{userId}`<br>`members:{roomId}` | 회원, 방, 참여 ID, 연결 ID, 역할, 참여 시각, 상태 | 회원당 한 창. 지연 퇴장은 현재 참여 ID 일치 시만 적용 |
| 재생 사본 | `playback:{roomId}` | 영상 목록(항목 ID, 순서, 유튜브 영상 ID, 제목, 채널, 썸네일, 길이), 선택 항목, 상태, 위치(ms), 기준 시각, 버전 | 방장만 조작. 종료 시 정리. 방의 영상은 DB에 저장하지 않으므로 영상 정보도 함께 저장 |
| 방장 복귀 | `host-wait:{roomId}` | 이전 재생 상태, 멈춘 위치, 복귀 기한, 참여 ID | 방장만 30초 대기 |
| 공개 채팅 | `public-chat:{type}` | 메시지 ID, 발신자, 내용, 작성 시각 | 유형별 최근 7일 및 최대 1,000건 유지 |

## STOMP · SSE 위치

- 브로커 설정과 SSE 연결 관리는 `com.sprint.mopl.global.config`에 둡니다.
- STOMP·SSE 핸들러는 각 도메인 소유 모듈(`watch`, `chat`, `notification`)의 `adapter/web/`에 둡니다.

## 구현하면서 정할 것

- 다중 서버 간 실시간 전달 방식(`서버 1 ↔ 서버 2`)은 구현하면서 정합니다.
- 모듈별로 남겨 둔 것은 [도메인 문서](./domain/README.md)의 각 문서에 있는 ‘정하지 않은 것’에 있습니다.
