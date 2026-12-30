# 대화 (`chat`)

> **(제안)** 이 붙은 내용은 팀이 아직 정하지 않았다.

## 목적 (Purpose)

회원끼리 1:1로 쪽지를 주고받고, 같은 유형의 작품을 좋아하는 회원들이 한곳에서 이야기하게 한다. 시청룸 안의 방 채팅은 [시청룸](./watch.md)이 맡는다.

## 분류와 역할 (Strategic Classification · Domain Roles)

- **지원 도메인 (제안)**: 함께 보는 회원들이 방 밖에서도 이야기하도록 돕는다.
- **주고받는 역할 (제안)**: 메시지를 저장하고 받는 사람에게 전한다.

## 용어 (Ubiquitous Language)

| 용어 | 뜻 |
|---|---|
| 쪽지(DM) | 두 회원만 보는 메시지 |
| 대화방 | 두 회원의 쪽지가 모이는 곳. 한 쌍에 하나다. **시청룸**과 다르다. |
| 읽음 위치 | 회원이 대화방에서 마지막으로 읽은 메시지 |
| 공개 채팅 | 작품 유형마다 하나씩, 로그인한 회원 모두가 보는 채팅 |

## 모델

```mermaid
classDiagram
    class Conversation["DM 대화방 Conversation · MySQL conversations"] {
        두 회원 ID
        최근 메시지 시각
    }
    class ConversationRead["읽음 위치 · MySQL conversation_reads"] {
        회원 ID
        마지막으로 읽은 메시지 ID
        읽은 시각
    }
    class DirectMessage["DM DirectMessage · MySQL direct_messages"] {
        보낸 회원 ID
        순서
        본문
    }
    class PublicMessage["공개 채팅 메시지 PublicMessage · Redis"] {
        유형 movie, tvSeries, sport
        보낸 회원 ID
        내용
        작성 시각
    }
    Conversation "1" *-- "0..2" ConversationRead : 포함
    Conversation "1" <.. "1..*" DirectMessage : 대화방 ID
```

- **두 회원은 ID가 작은 쪽을 앞에 저장한다**: 누가 먼저 보내든 한 쌍에 대화방이 하나만 생기고, 자신과의 대화방은 만들 수 없다.
- **받는 회원은 DM에 저장하지 않는다**: 대화방의 나머지 한 명이다. [Miro 27-4]에는 받는 사람도 적혀 있지만 DB 테이블에는 열이 없다.

## 들어오는 것 (Inbound Communication)

| 보내는 쪽 | 종류 | 내용 |
|---|---|---|
| 회원의 화면 | 명령 | 첫 쪽지로 대화 시작, 쪽지 보내기, 대화 읽음, 공개 채팅 보내기 |
| 회원의 화면 | 조회 | 대화방 목록과 상세, 이전 쪽지, 공개 채팅 이력 |

## 업무 규칙 (Business Decisions)

**대화방과 쪽지**

- 첫 메시지를 보낼 때 대화방과 메시지를 함께 저장한다. 화면을 열거나 취소하는 것으로는 만들지 않는다. (S03, [#13], [#34])
- 같은 두 회원은 대화방 하나를 계속 쓴다. (S03, [#34])
- 두 당사자만 보고, 보내고, 읽음을 바꾼다. 본인에게는 보낼 수 없다. (S03, [#13], [#34])
- 잠긴 회원에게는 쪽지를 보낼 수 없다. 이전 대화는 그대로 볼 수 있다. ([#34])
- 쪽지는 1~500자이고 공백만은 안 된다. 거절되면 보낸 사람이 알 수 있어야 한다. (S03, [#34])
- 대화를 열면 그때까지 받은 메시지를 읽음으로 바꾼다. 읽음 위치는 그 대화방에서 본인이 받은 메시지로만 정하고, 앞으로만 움직인다. (S03, [#34], [Miro v4 검토], [API 명세](../api/openapi.json))
- 대화의 읽음과 알림함의 읽음은 따로다. DM 알림을 읽어도 대화는 안 읽음으로 남는다. (S03, S04, [#11], [#34])
- 대화방은 상대 이름으로 찾고 최근 메시지 순으로 보여준다. (S03, [#13])
- 상대가 대화를 열어 두었으면 WebSocket으로만, 닫아 두었으면 SSE로 전달한다. (S03, S04, [#20], [#34])

**공개 채팅**

- 영화, TV 시리즈, 스포츠에 하나씩 모두 세 곳이다. (T02, [#33])
- 유형마다 최근 7일, 최대 1,000개를 둔다. 대화가 계속 이어져도 7일이 지난 메시지는 나오지 않는다. (T02, [#33], [Miro v4 검토])
- 들어올 때 이력을 한 번에 모두 준다. 더 불러오기는 없다. (T02, [#33])
- 이력에 있는 메시지가 실시간으로 다시 오면 ID로 한 번만 보여준다. (T02, [실시간 통신 규약](../api/realtime.md))
- 시청룸 안에서도 공개 채팅을 열 수 있다. 방 참여는 유지된다. (T01, [#33])
- 메시지는 1~500자이고 공백만은 안 된다. 보낸 사람과 시각은 서버가 채운다. (T02, [#33])

## 나가는 것 (Outbound Communication)

| 받는 쪽 | 종류 | 내용 |
|---|---|---|
| [회원](./user.md) | 조회 | 상대 회원이 있는지, 잠겼는지, 이름과 사진 |
| [알림](./notification.md) | 사건 | 쪽지가 도착함. 상대가 그 대화를 열어 두지 않았을 때, 저장이 끝난 뒤에 보낸다. |
| 회원의 화면 | 사건 | 열어 둔 대화의 새 쪽지, 보고 있는 유형의 새 공개 채팅 |

## 전제 (Assumptions)

맞지 않게 되면 설계를 다시 봐야 하는 것들이다.

- 대화는 항상 두 명이 한다. 여러 명이 하는 대화를 만들면 대화방 모델을 바꿔야 한다. (S03, [#34])
- 공개 채팅은 최근 7일이나 1,000개까지만 보면 충분하다. (T02, [#33])

## 확인할 지표 (Verification Metrics)

- 공개 채팅 이력 1,000개를 받는 시간과 크기. 크면 나눠서 받는 방법을 다시 본다. ([#33])

## 정하지 않은 것 (Open Questions)

- 상대가 대화를 열어 두었는지 판단하는 기준. Miro 추천은 그 대화의 WebSocket 주소를 구독 중이면 연 것으로 보는 것이다. ([#34], [Miro 10-1])
- 채팅과 DM이 거절됐을 때 알리는 형식. 지금 오류 형식은 재생 명령 기준이다. ([#14], [#33], [#34], [Miro 10-1])
- 당사자가 아닌 회원이 대화방을 열 때의 응답 코드. API 문서에 403과 404가 둘 다 있다. Miro 추천은 404다. ([#13], [Miro 10-2])
- 공개 채팅의 Redis 자료 구조. 메시지마다 만료 시각이 달라 키 만료만으로는 7일을 지킬 수 없다. ([#33])

## 자세한 내용

[DB 안내](../db/README.md) · [Redis 키 표](../architecture.md#redis-키-표) · [실시간 통신 규약](../api/realtime.md) · [API 명세](../api/openapi.json)

[#11]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/11
[#13]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/13
[#14]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/14
[#20]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/20
[#33]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/33
[#34]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/34
[Miro 10-1]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333336
[Miro 10-2]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333338
[Miro 27-4]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694084824084
[Miro v4 검토]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694165622540
