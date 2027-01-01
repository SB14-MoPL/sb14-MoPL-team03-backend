# 도메인 문서 안내

일곱 모듈이 각각 무엇을 맡고 어떤 규칙을 지켜야 하는지 정리한 문서다. 이슈를 시작할 때 담당 모듈의 문서를 먼저 읽는다.

| 문서 | 맡는 일 | 애그리거트 | 관련 이슈 |
|---|---|---|---|
| [회원과 계정](./user.md) | 가입, 로그인, 권한과 잠금, 임시 비밀번호, 프로필 | 회원, 로그인 세션, 임시 비밀번호 | [#7], [#8], [#15], [#16], [#17], [#18], [#41] |
| [작품과 리뷰](./content.md) | 작품 수집과 관리, 탐색, 리뷰와 평점 | 작품, 리뷰 | [#9], [#10], [#21], [#22], [#24], [#40], [#42], [#43] |
| [플레이리스트](./playlist.md) | 영상 목록, 구독, 반응, 댓글 | 플레이리스트, 구독, 반응, 댓글 | [#23], [#25], [#26], [#27], [#28], [#29], [#30], [#31] |
| [시청룸](./watch.md) | 방 개설·입장·종료, 함께 재생, 방 채팅 | 시청룸, 회원별 참여, 공동 재생 | [#32], [#33], [#35], [#36], [#37], [#38], [#39] |
| [대화](./chat.md) | DM, 읽음 위치, 공개 채팅 | DM 대화방, DM, 공개 채팅 메시지 | [#13], [#33], [#34] |
| [팔로우](./follow.md) | 회원 사이의 팔로우 | 팔로우 | [#12] |
| [알림](./notification.md) | 알림 저장, 읽음, 정리, SSE 전달 | 알림 | [#11], [#19], [#20] |

애그리거트 17개는 [Miro 27-2]에서 팀이 정했다. 저장 위치와 참조는 [Miro 27-4]와 `V1__init_schema.sql`을 따른다.

## 문서를 읽는 법

일곱 문서는 모두 아래 항목을 같은 순서로 쓴다.

| 항목 | 담긴 내용 |
|---|---|
| 목적, 분류와 역할 | 이 모듈이 왜 있고 서비스에서 얼마나 중요한가 |
| 용어 | 이 모듈에서 쓰는 말의 뜻 |
| 모델 | 애그리거트와 꼭 알아야 할 값, 저장 위치 |
| 들어오는 것, 나가는 것 | 화면이나 다른 모듈과 주고받는 명령, 조회, 사건 |
| 업무 규칙 | 꼭 지켜야 하는 것. 노션 v4와 Miro의 팀 결정이 기준이고, 이슈에서 구체화한 규칙도 있다. |
| 전제, 확인할 지표 | 맞지 않으면 설계를 다시 볼 조건과 그것을 알아챌 방법 |
| 정하지 않은 것 | 구현하면서 정하려고 남겨 둔 것과 자료끼리 다른 내용 |

‘정하지 않은 것’은 대부분 빠뜨린 것이 아니라 **일부러 남겨 둔 것**이다. 구현하다가 문제를 만나면 그때 고민해서 정하고, 정한 내용과 이유를 해당 문서에 적는다. 함께 적힌 Miro 추천은 참고용이며 팀 결정이 아니다. 다른 이슈가 기다리는 항목은 그 이슈를 시작하기 전에 먼저 정한다.

- **명령**은 무엇을 해 달라는 요청, **조회**는 값을 물어보는 것, **사건**은 이미 일어난 일을 알리는 것이다. 모듈끼리 실제로 어떻게 부를지는 아래 ‘여러 모듈이 함께 정할 것’이 정해진 뒤에 확정한다.
- **애그리거트**는 한 번에 함께 저장하고 규칙을 함께 지키는 묶음이다.
- **관계 그림**에서 점선 화살표는 ID로 가리키는 것, 마름모 실선은 한 묶음에 들어 있는 것이다. 다른 모듈은 그리지 않았다.
- **영어 이름**은 [Miro 27-1]의 제안과 [아키텍처](../architecture.md)의 예시에서 가져왔다. 아직 엔티티 코드가 없으므로 구현하면서 바꾸면 문서도 함께 고친다. 영어 이름이 없는 항목은 자료에 이름이 없는 것이다.
- **규칙 끝의 괄호**는 요구사항 ID와 근거다. 테스트할 조건은 그 이슈의 완료 조건에서 찾는다.
- **(제안)** 과 ‘Miro 추천’은 팀 결정이 아니다. 업무 규칙에 붙은 **(제안)** 은 노션 v4가 제안값으로 적었고 이슈의 완료 조건이나 요구사항에 들어간 내용이다.
- DB 열, 자료형, API 주소와 요청 형식은 여기에 옮겨 적지 않는다. [API 명세](../api/openapi.json), [실시간 통신 규약](../api/realtime.md), [DB 안내](../db/README.md)를 본다.

## 여러 문서에서 함께 쓰는 용어

| 용어 | 뜻 |
|---|---|
| 작품 | 영화, TV 시리즈 또는 스포츠 경기 한 건. 코드에서는 `Content` |
| 플레이리스트 | 회원이 한 작품에 연결해 저장한 유튜브 영상 모음 |
| 재생 목록 | 한 시청룸에서 쓰는 영상과 순서. 플레이리스트에서 복사한 영상과 방장이 직접 넣은 링크가 들어감 |
| 방장 | 시청룸을 만들고 재생을 조작하는 회원. 플레이리스트 작성자와 다를 수 있음 |
| 참여 ID | 회원이 방에 들어올 때마다 새로 받는 값(코드에서는 `participationId`, API에서는 `membershipId`). 늦게 온 요청을 가려내는 데 씀 |
| 연결 ID | 창마다 다르게 받는 WebSocket 연결 값(`connectionId`) |

검색어는 모든 검색에서 50자까지다. ([노션 v4] 입력 길이 표)

## 여러 모듈이 함께 정할 것

아래는 문서를 대조하면서 찾은 내용이다. 구현하면서 함께 정한다.

**1. 서로 조회하는 모듈의 의존 방향**

`ArchitectureTest`는 두 모듈이 서로의 `api`를 쓰기만 해도 순환으로 보고 실패한다. 순환이 생기면 이벤트로 처리하기로 했다([Miro 9-3]). 아래 두 곳은 그대로 만들면 걸릴 수 있다.

| 모듈 | 한쪽 방향 | 반대 방향 |
|---|---|---|
| 작품 ↔ 시청룸 | 시청룸이 작품이 있는지 확인한다. | 작품 목록이 시청 인원을 조회한다. |
| 회원 ↔ 시청룸 | 시청룸이 회원의 이름과 사진을 조회한다. | 회원이 세션이 끝난 회원을 방에서 내보내고, 프로필에 시청 중인 작품을 조회한다. |

팔로우 수나 플레이리스트 수는 MySQL에 있어 조회용 조인 예외를 쓸 수 있다. 시청 인원과 참여 정보는 Redis에 있어 조인할 수 없고, 값을 바로 받아야 하는 조회라 이벤트로 바꾸는 방법도 구현하면서 정해야 한다. 관련 이슈는 [#9], [#18], [#37]이다.

**2. 이벤트 이름과 필드**

일곱 가지 알림 사건의 형식이 정해지지 않았다. 여러 이슈가 [#19]를 기다린다.

**3. 실시간 오류 형식**

재생, 채팅, DM이 거절됐을 때 알리는 형식을 하나로 맞춰야 한다. 관련 이슈는 [#14], [#33], [#34], [#39]이고 추천안은 [Miro 10-1]에 있다.

**4. 한 번에 받는 개수**

회원, 알림, DM 대화방 목록은 [노션 v4]의 시안 값이 10개인데 프론트는 20개를 요청한다. Miro 추천은 20개다. ([Miro 10-2])

**5. 이름이 다른 곳**

| 대상 | Miro 27-1 | 저장소 |
|---|---|---|
| 구독 | `Subscription` | [아키텍처](../architecture.md) 예시는 `PlaylistSubscription`, 테이블은 `subscriptions` |
| 임시 비밀번호 | `TempPassword` | 테이블은 `temporary_passwords` |

## 애그리거트를 가리키는 방법

같은 모듈의 애그리거트는 객체로 직접 참조할 수 있고, 다른 모듈의 애그리거트는 ID로만 가진다([아키텍처](../architecture.md)). 리뷰→작품, 구독·반응·댓글→플레이리스트가 같은 모듈에 해당한다. 각 문서의 관계 그림은 [Miro 27-1]을 따라 ID 기준으로 그렸다.

## 문서와 코드가 달라지지 않게 하기

값이나 규칙을 바꾸는 PR에는 해당 모듈 문서의 수정도 함께 넣는다.

## 기준 자료

[노션 v4] · [Miro 03] · [Miro 21] · [Miro 27-1] · [Miro 27-2] · [Miro 27-3] · [Miro 27-4] · [Miro v4 검토] · [Miro 정할 것] · [Miro 9-3] · [Miro 10-1] · [Miro 10-2] · [아키텍처](../architecture.md)

2026-12-28에 노션 v4 원문, 위 Miro 프레임, API 기준본 4.0.0, `dev` 브랜치 `2469fa4`, 이슈 본문을 대조해 작성했다. 노션 v4나 Miro의 팀 결정이 바뀌면 그쪽을 따르고 이 문서도 고친다.

자료끼리 다를 때는 이렇게 본다.

- **기준은 우리 팀이 다시 정의한 [노션 v4]와, 이를 바탕으로 정한 Miro의 팀 결정이다.** 코드잇 원본 요구사항과 Swagger는 참고만 한다.
- API는 [Miro 03] 화면별 API 지도와 이를 옮긴 [API 명세](../api/openapi.json)를 따른다.
- Miro에서 v4보다 먼저 쓴 워크숍 메모가 v4와 다르면 v4를 따른다. ‘추천’과 ‘제안’은 팀 결정이 아니다.

[#7]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/7
[#8]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/8
[#9]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/9
[#10]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/10
[#11]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/11
[#12]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/12
[#13]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/13
[#14]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/14
[#15]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/15
[#16]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/16
[#17]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/17
[#18]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/18
[#19]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/19
[#20]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/20
[#21]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/21
[#22]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/22
[#23]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/23
[#24]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/24
[#25]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/25
[#26]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/26
[#27]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/27
[#28]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/28
[#29]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/29
[#30]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/30
[#31]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/31
[#32]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/32
[#33]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/33
[#34]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/34
[#35]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/35
[#36]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/36
[#37]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/37
[#38]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/38
[#39]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/39
[#40]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/40
[#41]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/41
[#42]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/42
[#43]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/43
[Miro 03]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694173121941
[Miro 10-1]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333336
[Miro 10-2]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333338
[Miro 21]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764693974801019
[Miro 27-1]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694079770829
[Miro 27-2]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694080184788
[Miro 27-3]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694084824083
[Miro 27-4]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694084824084
[Miro 9-3]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694227942127
[Miro v4 검토]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694165622540
[Miro 정할 것]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694163628210
[노션 v4]: https://app.notion.com/p/v4-ea8ff2cbac808269892d01467d9394b4
