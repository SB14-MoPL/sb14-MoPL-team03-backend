# 회원과 계정 (`user`)

> **(제안)** 이 붙은 내용은 팀이 아직 정하지 않았다.

## 목적 (Purpose)

누가 서비스를 쓰고 있는지 확인하고, 그 회원이 무엇을 할 수 있는지 정한다. 팔로우 관계는 [팔로우](./follow.md)가, 지금 보고 있는 작품은 [시청룸](./watch.md)이 정한다.

## 분류와 역할 (Strategic Classification · Domain Roles)

- **일반 도메인 (제안)**: 가입과 로그인은 대부분의 서비스에 있는 기능이다. 모플만의 규칙은 세션이 끝날 때 시청룸도 정리하는 것이다.
- **기준을 정하는 역할 (제안)**: 다른 모듈은 여기서 정한 회원, 권한, 세션을 따른다.

## 용어 (Ubiquitous Language)

| 용어 | 뜻 |
|---|---|
| 로그인 세션 | 회원이 지금 로그인해 있다는 기록. 회원당 하나다. |
| 임시 비밀번호 | 비밀번호를 잊은 회원에게 메일로 보내는, 3분 동안 쓸 수 있는 비밀번호 |
| 잠금 | 관리자가 회원의 로그인을 막은 상태 |
| 권한 | `ADMIN`(관리자) 또는 `USER`(일반 회원) |
| 소셜 계정 (심화) | Google이나 Kakao 계정과 회원을 이은 정보 |

## 모델

```mermaid
classDiagram
    class User["회원 User · MySQL users"] {
        이메일
        이름
        비밀번호 해시
        프로필 사진
        권한 ADMIN, USER
        잠금 여부
    }
    class LoginSession["로그인 세션 LoginSession · Redis"] {
        세션 ID
        토큰 버전
        리프레시 토큰 해시
        만료 시각
    }
    class TempPassword["임시 비밀번호 TempPassword · MySQL temporary_passwords"] {
        임시 비밀번호 해시
        발급 시각
        만료 시각
    }
    class SocialAccount["소셜 계정 심화 · MySQL social_accounts"] {
        제공자 GOOGLE, KAKAO
        제공자가 준 식별자 subject
    }
    User "1" <.. "0..1" LoginSession : 회원 ID
    User "1" <.. "0..1" TempPassword : 회원 ID
    User "1" <.. "0..*" SocialAccount : 회원 ID
```

- **재요청 제한은 Redis `reset:{emailKey}`에 따로 둔다**: 가입하지 않은 이메일에도 똑같이 적용해야 하기 때문이다.
- **소셜 계정은 팀이 정한 애그리거트 17개에 없다**: 어디에 둘지는 아래 ‘정하지 않은 것’에 있다.

## 들어오는 것 (Inbound Communication)

| 보내는 쪽 | 종류 | 내용 |
|---|---|---|
| 방문자의 화면 | 명령 | 가입, 로그인, 토큰 재발급, 임시 비밀번호 요청, 소셜 로그인(심화) |
| 회원의 화면 | 명령 | 로그아웃, 비밀번호 변경, 이름과 사진 변경 |
| 회원의 화면 | 조회 | 프로필 |
| 관리자의 화면 | 명령 | 권한 변경, 잠금과 잠금 해제 |
| 관리자의 화면 | 조회 | 이름이나 이메일로 회원 찾기 |
| [플레이리스트](./playlist.md), [시청룸](./watch.md), [대화](./chat.md), [팔로우](./follow.md) | 조회 | 회원이 있는지, 잠겼는지, 이름과 사진 |

## 업무 규칙 (Business Decisions)

**가입**

- 이메일은 소문자로 바꿔 저장하고 한 번만 가입할 수 있다. 254자까지다. (U02, [#7])
- 이름은 2~20자, 비밀번호는 8~64자다. 비밀번호는 해시로만 저장하고 응답과 로그에 남기지 않는다. (U02, [#7])
- 가입한 회원은 잠기지 않은 `USER`다. (U02, [#7])
- 서버를 시작할 때 관리자 계정이 없으면 만들고, 있으면 그대로 둔다. (U01, [#7])

**로그인과 세션**

- 회원당 세션은 하나다. 다시 로그인하면 이전 세션이 끝난다. (U02, [#8])
- 요청마다 JWT와 Redis 세션이 모두 유효한지 확인한다. JWT가 만료되지 않았어도 세션이 끝났으면 거절한다. (U02, [#8])
- 토큰을 재발급하면 리프레시 토큰도 바뀐다. 이미 쓴 리프레시 토큰은 거절한다. (U02, [#8])
- 로그아웃하면 세션을 지우고 모든 창의 WebSocket과 SSE를 끊는다. (U02, [#8], [#14], [#20])
- 로그인 실패 응답으로 가입 여부를 알 수 없게 한다. (U02, [#8])
- 변경 요청은 CSRF도 확인한다. 쿠키 `XSRF-TOKEN`의 값을 헤더 `X-XSRF-TOKEN`으로 받는다. (U02, [#7])

**권한과 잠금**

- 관리자만 회원을 찾고 권한과 잠금을 바꾼다. 본인의 권한과 잠금은 바꿀 수 없다. (U01, [#16], [#17])
- 잠그거나 권한을 바꾸면 바로 로그아웃시키고 연결을 끊는다. 30초 대기는 없다. (U01, W06, [#17])
- 잠긴 회원은 잠금을 풀어야 다시 로그인할 수 있다. (U01, [#8], [#17])
- 잠긴 회원에게는 새로 팔로우하거나 쪽지를 보낼 수 없다. 이미 있는 글, 대화, 팔로우는 숨기거나 지우지 않는다. ([#12], [#34])
- 권한이 실제로 바뀌면 당사자에게 알린다. 이미 같은 권한이면 세션을 유지하고 알리지 않는다. 잠금은 알림이 없다. (S04, [#17])
- 방 종료가 실패해도 권한과 잠금 변경은 남는다. (U01, W06, [#17])

**임시 비밀번호**

- 3분 안에 로그인하지 않으면 임시 비밀번호는 사라지고 기존 비밀번호를 그대로 쓴다. (U03, [#15])
- 임시 비밀번호로 로그인하는 순간 그것이 새 비밀번호가 된다. ‘나중에 하기’는 화면만 닫는다. (U03, [#15], [Miro v4 검토])
- 이메일마다 180초에 한 번만 요청할 수 있다. 더 빨리 요청하면 429와 `Retry-After`로 답한다. 다시 받으면 앞의 것은 쓸 수 없다. (U03, [#15])
- 가입하지 않은 이메일과 소셜로만 가입한 회원에게도 같은 응답을 주고, 메일은 보내지 않는다. 응답 시간으로도 알 수 없게 한다. (U03, [#15])
- 비밀번호는 본인만 바꾼다. 바꾸면 남은 임시 비밀번호를 지운다. (U03, [#15])

**프로필과 소셜 로그인**

- 이름과 사진은 본인만 바꾼다. 보낸 값만 바뀐다. (S01, [#18])
- 프로필 사진은 JPG·PNG·WebP, 5MB까지다. 확장자가 아니라 파일 내용으로 확인하고, 어긋나면 400으로 거절한다. 형식과 크기는 #6에서 Miro 추천대로 정했고 팀 확인을 받는 중이다. (S01, [#6], [Miro 10-1])
- 사진을 바꾸면 커밋된 뒤 이전 파일을 지운다. (S01, [#6], [#18])
- 프로필에 이메일을 넣지 않는다. 다른 회원도 볼 수 있기 때문이다. (S01, [#18])
- 소셜 회원은 제공자와 `subject`로 찾는다. 같은 이메일의 기존 회원과 자동으로 합치지 않고, 기존 방법으로 로그인하라고 안내한다. (U04 심화, [#41])
- 카카오에서 이메일을 받지 못하면 원안의 대체 주소 규칙을 쓴다. 로그인에 실패하면 `error`와 `error_message`를 로그인 화면에 전달한다. (U04 심화, [#41])
- 회원 탈퇴는 만들지 않는다. ([노션 v4] 이번 범위 제외, [Miro v4 검토])

### 세션이 끝나면 무엇이 따라오는가

| 상황 | 세션 | 방장이라면 | 종료 사유 | 알림 |
|---|---|---|---|---|
| 로그아웃 | 끝남 | 방 종료 | `HOST_SIGNED_OUT` | 없음 |
| 다른 기기에서 로그인 | 새 세션으로 바뀜 | 방 종료. 끊겨서 대기 중이었다면 방을 유지한다. | `HOST_SIGNED_OUT` | 없음 |
| 권한 변경 | 끝남 | 방 종료 | `HOST_SIGNED_OUT` | 당사자에게 |
| 잠금 | 끝남 | 방 종료 | `HOST_LOCKED` | 없음 |

참여자라면 네 경우 모두 본인만 퇴장한다.

## 나가는 것 (Outbound Communication)

| 받는 쪽 | 종류 | 내용 |
|---|---|---|
| [시청룸](./watch.md) | 명령 | 세션이 끝난 회원의 방 종료 또는 퇴장 |
| [알림](./notification.md) | 사건 | 권한이 바뀜. 실제로 바뀐 뒤에 보낸다. |
| [팔로우](./follow.md), [플레이리스트](./playlist.md), [시청룸](./watch.md) | 조회 | 프로필에 보여줄 팔로워 수와 팔로우 수, 내 팔로우 ID, 플레이리스트 수, 시청 중인 작품 |
| 메일 서비스 | 명령 | 임시 비밀번호 보내기 |
| Google, Kakao (심화) | 조회 | 소셜 로그인한 사람의 정보 |

## 전제 (Assumptions)

맞지 않게 되면 설계를 다시 봐야 하는 것들이다.

- 한 회원은 한 번에 한 기기에서만 로그인한다. 여러 기기를 허용하려면 세션과 시청룸 규칙을 함께 바꿔야 한다. (U02, [#8])
- 회원의 권한은 두 가지면 충분하다. (U01, [#17])

## 확인할 지표 (Verification Metrics, 제안)

- 세션을 끝낸 뒤 방 정리에 실패한 횟수. 많으면 회원과 시청룸을 잇는 방법을 다시 본다.

## 정하지 않은 것 (Open Questions)

- 액세스·리프레시 토큰의 유효 시간. Miro 추천은 30분과 7일이며 팀 결정 칸이 비어 있다. ([#8], [Miro 10-1])
- 본인의 권한·잠금을 바꾸려 할 때의 응답 코드. API 문서에 403과 409가 둘 다 있다. Miro 추천은 403이다. ([#17], [Miro 10-2])
- 다른 회원 프로필의 `role`과 `locked` 공개. 지금 API는 모두에게 준다. Miro 추천은 본인과 관리자에게만 주는 것이다. ([#18], [Miro 10-2])
- 잠금 필드 이름. 회원 응답과 잠금 요청은 [API 안내](../api/README.md)에서 `locked`로 확정했지만, 회원 검색의 조건과 정렬은 아직 `isLocked`다. 노션 v4도 `isLocked`라 맞춰야 한다. ([노션 v4] U02 비교표)
- 소셜 계정을 회원 애그리거트에 넣을지 따로 둘지. [#41]의 ‘시작 전에 정할 것’에도 없는 항목이다. ([#41])
- 임시 비밀번호 메일을 보낼 서비스 ([#15])
- 시청룸과 서로 조회하면 순환 의존이 된다. 순환이 생기면 이벤트로 처리하기로 했지만, 프로필에 보여줄 시청 중인 작품처럼 바로 값을 받아야 하는 조회를 어떻게 할지는 남아 있다. ([#18], [#37], [Miro 9-3])

## 자세한 내용

[DB 안내](../db/README.md) · [Redis 키 표](../architecture.md#redis-키-표) · [API 명세](../api/openapi.json)

[#6]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/6
[#7]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/7
[#8]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/8
[#12]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/12
[#14]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/14
[#15]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/15
[#16]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/16
[#17]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/17
[#18]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/18
[#20]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/20
[#34]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/34
[#37]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/37
[#41]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/41
[Miro 10-1]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333336
[Miro 10-2]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333338
[Miro 9-3]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694227942127
[Miro v4 검토]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694165622540
[노션 v4]: https://app.notion.com/p/v4-ea8ff2cbac808269892d01467d9394b4
