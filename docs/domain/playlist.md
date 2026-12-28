# 플레이리스트 (`playlist`)

> **(제안)** 이 붙은 내용은 팀이 아직 정하지 않았다.

## 목적 (Purpose)

회원이 작품에 어울리는 유튜브 영상을 모아 두고, 다른 회원이 찾아서 구독하고 반응하게 한다. 방 안에서 쓰는 재생 목록은 [시청룸](./watch.md)이 따로 관리한다.

## 분류와 역할 (Strategic Classification · Domain Roles)

- **핵심 도메인 (제안)**: 시청룸에서 함께 볼 영상이 여기서 준비된다.
- **만들고 고치는 역할 (제안)**: 회원이 영상 목록을 만들고 다듬는 곳이다.

## 용어 (Ubiquitous Language)

| 용어 | 뜻 |
|---|---|
| 플레이리스트 | 회원이 한 작품에 연결해 저장한 유튜브 영상 모음. 방에서 쓰는 **재생 목록**과 다르다. |
| 영상 항목 | 플레이리스트에 담긴 영상 하나 |
| 구독 | 플레이리스트에 영상이 추가되면 알림을 받는 것. 회원을 따르는 **팔로우**와 다르다. |
| 반응 | 좋아요(`LIKE`) 또는 싫어요(`DISLIKE`) |
| 관련도 | 좋아요 수에서 싫어요 수를 뺀 값으로 시작하는 정렬 기준 |

## 모델

```mermaid
classDiagram
    class Playlist["플레이리스트 Playlist · MySQL playlists"] {
        작품 ID
        작성자 ID
        제목
        설명
        삭제 시각
    }
    class PlaylistItem["영상 항목 PlaylistItem · MySQL playlist_items"] {
        유튜브 영상 ID
        순서
        영상 제목, 채널, 썸네일, 길이
        추가한 시각
    }
    class Subscription["구독 Subscription · MySQL subscriptions"] {
        회원 ID
    }
    class Reaction["반응 Reaction · MySQL reactions"] {
        회원 ID
        종류 LIKE, DISLIKE
    }
    class Comment["댓글 Comment · MySQL comments"] {
        작성자 ID
        본문
    }
    Playlist "1" *-- "1..*" PlaylistItem : 포함
    Playlist "1" <.. "0..*" Subscription : 플레이리스트 ID
    Playlist "1" <.. "0..*" Reaction : 플레이리스트 ID
    Playlist "1" <.. "0..*" Comment : 플레이리스트 ID
```

- **영상 항목만 플레이리스트와 한 묶음이다**: 영상이 한 개 이상이고 겹치지 않아야 한다는 규칙을 플레이리스트가 지키기 때문이다.

## 들어오는 것 (Inbound Communication)

| 보내는 쪽 | 종류 | 내용 |
|---|---|---|
| 회원의 화면 | 명령 | 플레이리스트 만들기, 수정, 삭제, 영상 추가와 빼기 |
| 회원의 화면 | 명령 | 구독과 취소, 반응 누르기, 댓글 쓰기·수정·삭제 |
| 회원의 화면 | 조회 | 링크 미리 확인, 작품별 탐색, 검색, 상세, 프로필의 보유·구독 목록 |
| [작품](./content.md) | 사건 | 작품이 삭제됨 (`ContentDeletedEvent`) |
| [시청룸](./watch.md) | 조회 | 방으로 복사할 영상 목록, 추가하는 링크가 재생되는지 |
| [알림](./notification.md) | 조회 | 영상 추가를 알릴 구독자 ID 목록 |
| [회원](./user.md) | 조회 | 프로필에 보여줄 플레이리스트 수 |

## 업무 규칙 (Business Decisions)

**만들기와 영상**

- 플레이리스트는 작품 하나에 속하고 영상이 한 개 이상 있어야 한다. 한 작품에 여러 회원이 각자 만들 수 있다. (P01, [#23])
- 만들 때 모든 링크를 다시 확인한다. 하나라도 실패하면 플레이리스트와 알림을 남기지 않는다. (P01, P08, [#23])
- 없는 영상, 비공개, 외부 재생 제한 영상은 이유를 알리고 저장하지 않는다. 링크는 500자까지다. (P08, [#23], [노션 v4])
- 주소가 달라도 영상 ID가 같으면 같은 영상이다. `watch`, `youtu.be`, `shorts`, `embed` 주소를 같은 ID로 정리한다. (P08, [#23])
- 한 플레이리스트에 같은 영상을 한 번만 담는다. 다른 플레이리스트에는 담을 수 있다. (P03, [#25])
- 뺀 영상은 행을 삭제한다. 마지막 영상은 뺄 수 없고, 두 개를 동시에 빼도 한 개는 남아야 한다. (P03, [#25], [노션 v4])
- 순서는 추가한 순서로 고정한다. 바꾸는 기능은 없다. (P03, [#25], [Miro v4 검토])

**수정과 삭제**

- 작성자와 관리자만 정보를 고치고, 영상을 추가하고 빼고, 전체를 삭제한다. 관리자가 추가하는 링크도 똑같이 확인한다. (P02, P03, [#25], [#26], [Miro 정할 것])
- 제목은 1~50자(공백만은 안 됨), 설명은 1~500자다. 둘 다 그대로면 수정을 거절한다. (P02, [#26])
- 삭제하면 `deleted_at`을 채우고 영상과 댓글도 보여주지 않는다. (P02, [#26])
- 정보 수정과 삭제는 알림을 만들지 않는다. 관리자가 직접 삭제해도 같다. (P02, S04, [#19], [#26])
- 이미 방에 불러온 재생 목록은 원본을 고치거나 삭제해도 그대로다. (W02, [#25], [#36])

**구독, 반응, 댓글**

- 본인의 플레이리스트는 구독할 수 없고, 같은 플레이리스트는 한 번만 구독한다. (P07, [#29])
- 구독과 좋아요는 서로 영향을 주지 않는다. 좋아요를 취소해도 구독이 남는다. (P07, [노션 v4])
- 회원마다 반응은 하나다. 같은 반응을 다시 누르면 취소하고, 반대를 누르면 바꾼다. 취소는 `DELETE`로 따로 받아, 같은 요청이 두 번 와도 결과가 같다. (P04, [#27])
- 반응은 작품 평점에 넣지 않는다. (C04, P04, [#27])
- 댓글은 1~500자(공백만은 안 됨)이고 한 회원이 여러 개 쓸 수 있다. 작성자와 관리자만 고치고 지우며, 지우면 행을 삭제한다. 화면은 처음에 최신순으로 요청하고, 오래된순도 고를 수 있다. (P04, [#28], [노션 v4])

**탐색**

- 플레이리스트 탭은 작품별로 묶고, 작품 순서를 저장 순번(`catalog_no`)으로 고정한다. 정렬은 각 작품 안의 플레이리스트에만 적용한다. (P05, [#31], [Miro v4 검토])
- 탭에서는 플레이리스트 제목, 작품 제목, 작성자 이름으로 찾고 작품 유형으로 거른다. 좋아요 수가 같으면 ID 순이다. 맞는 플레이리스트가 없는 작품은 나오지 않는다. (P05, [#31], [노션 v4])
- 작품 상세에서는 그 작품의 플레이리스트만 제목과 작성자로 찾는다. 내가 만든 목록만 볼 수도 있다. (P09, [#31], [노션 v4])
- 관련도는 좋아요 수에서 싫어요 수를 뺀 값으로 시작하고, 같으면 최신순이다. 가중치는 구현하면서 조정한다. (P09, [#31], [노션 v4])
- 미리보기는 화면에서만 처리한다. 시청룸 참여와 프로필이 바뀌지 않는다. (P06, [노션 v4])

## 나가는 것 (Outbound Communication)

| 받는 쪽 | 종류 | 내용 |
|---|---|---|
| [작품](./content.md) | 조회 | 만들 때 작품이 있고 삭제되지 않았는지 |
| [회원](./user.md) | 조회 | 플레이리스트와 댓글 작성자의 이름과 사진 |
| 유튜브 | 조회 | 영상이 재생되는지, 제목과 채널, 썸네일, 길이 |
| [알림](./notification.md) | 사건 | 플레이리스트가 생김. 작성자의 팔로워가 받는다. |
| [알림](./notification.md) | 사건 | 영상이 추가됨. 구독자가 받는다. |
| [알림](./notification.md) | 사건 | 새 구독. 작성자가 받는다. |

알림으로 보내는 사건은 모두 저장이 끝난 뒤에 보낸다.

## 전제 (Assumptions)

맞지 않게 되면 설계를 다시 봐야 하는 것들이다.

- 영상은 유튜브 링크만 다룬다. (P08, [#23])
- 영상 순서를 바꿀 필요가 없다. 바꿀 수 있게 하면 순서를 저장하는 방법부터 다시 정해야 한다. (P03, [Miro v4 검토])

## 확인할 지표 (Verification Metrics, 제안)

- 유튜브가 응답하지 않아 503으로 끝난 요청 수. 많으면 확인하는 방법을 바꾼다.

## 정하지 않은 것 (Open Questions)

- **‘내가 만든 목록만 보기’가 API와 이슈에 없다.** 노션 v4의 P09에는 있다. `GET /api/contents/{contentId}/playlists`에 조건을 더할지, 요구사항에서 뺄지 정해야 한다. ([#31], [노션 v4])
- 최신순의 기준. API는 `updatedAt`, DB 인덱스는 `created_at`이다. 영상을 추가하면 위로 올라가는지도 정해야 한다. Miro 추천은 수정 시각이다. ([#31], [Miro 10-2])
- 프로필의 보유·구독 목록 순서. Miro 추천은 만든 목록은 수정한 순서, 구독한 목록은 구독한 순서다. ([#30], [Miro 10-2])
- `sortBy`를 보내지 않았을 때의 기본 정렬 ([#31])
- 탭에서 한 작품의 목록을 이어 볼 때의 조건. 탐색에는 작성자와 구독자 조건이 있지만 이어 보기 API에는 없다. ([#31])
- 설명에 공백만 써도 되는지. API는 거절하지만 DB에는 조건이 없다. ([#23], [#26])
- 영상 항목의 공통 부모. `playlist_items`에는 `created_at`이 없고 `added_at`이 있어 `BaseEntity`를 그대로 상속하면 열이 맞지 않는다. ([DB 안내](../db/README.md))
- 영상 확인 방법. 외부 재생 제한과 길이를 알려면 YouTube Data API 키가 필요하고 하루 사용량 제한이 있다. ([#23])

## 자세한 내용

[DB 안내](../db/README.md) · [API 명세](../api/openapi.json)

[#19]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/19
[#23]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/23
[#25]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/25
[#26]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/26
[#27]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/27
[#28]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/28
[#29]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/29
[#30]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/30
[#31]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/31
[#36]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/36
[Miro 10-2]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333338
[Miro v4 검토]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694165622540
[Miro 정할 것]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694163628210
[노션 v4]: https://app.notion.com/p/v4-ea8ff2cbac808269892d01467d9394b4
