# 작품과 리뷰 (`content`)

> **(제안)** 이 붙은 내용은 팀이 아직 정하지 않았다.

## 목적 (Purpose)

함께 볼 영화, TV 시리즈, 스포츠 경기를 모아 두고, 회원이 찾아보고 평가하게 한다. 유튜브 영상 링크는 [플레이리스트](./playlist.md)가, 시청 인원은 [시청룸](./watch.md)이 관리한다.

## 분류와 역할 (Strategic Classification · Domain Roles)

- **지원 도메인 (제안)**: 플레이리스트와 시청룸이 작품을 기준으로 만들어지도록 받쳐 준다.
- **외부 정보를 들여오는 역할 (제안)**: TMDB와 The Sports DB의 정보를 모플의 작품으로 바꾼다.

## 용어 (Ubiquitous Language)

| 용어 | 뜻 |
|---|---|
| 작품 | 영화, TV 시리즈 또는 스포츠 경기 한 건 |
| 수집처 | 작품 정보가 온 곳. `TMDB`, `SPORTS_DB`, `ADMIN`(관리자가 직접 등록) |
| 외부 ID | 수집처가 그 작품에 붙인 번호 |
| 관리자 수정 여부 | 관리자가 고친 작품이라는 표시. 자동 갱신에서 뺀다. |
| 저장 순번 | 저장한 순서대로 붙는 번호(`catalog_no`). 플레이리스트 탭에서 작품 순서를 고정한다. |
| 숨김 | 행은 남기고 `deleted_at`을 채워 보이지 않게 하는 것 |

## 모델

```mermaid
classDiagram
    class Content["작품 Content · MySQL contents"] {
        유형 movie, tvSeries, sport
        수집처와 외부 ID
        제목, 설명, 태그, 썸네일
        관리자 수정 여부
        평점 합계와 리뷰 수
        저장 순번
        삭제 시각
    }
    class Review["리뷰 Review · MySQL reviews"] {
        작성자 ID
        평점
        본문
        숨긴 시각
    }
    Content "1" <.. "0..*" Review : 작품 ID
```

- **평균 평점은 저장하지 않는다**: 합계를 리뷰 수로 나눈다. 리뷰가 없으면 0이다.
- **작품과 리뷰는 애그리거트가 다르지만 평점은 같은 트랜잭션에서 바꾼다**: 리뷰와 평점 합계가 어긋나지 않게 하기 위해서다.

## 들어오는 것 (Inbound Communication)

| 보내는 쪽 | 종류 | 내용 |
|---|---|---|
| 관리자의 화면 | 명령 | 작품 등록, 수정, 삭제 |
| 회원의 화면 | 명령 | 리뷰 등록, 수정, 삭제 |
| 회원의 화면 | 조회 | 작품 목록, 검색, 상세, 리뷰 목록 |
| 자정 배치 | 명령 | 작품 수집 |
| [플레이리스트](./playlist.md), [시청룸](./watch.md) | 조회 | 작품이 있고 삭제되지 않았는지, 작품 제목(시청룸) |

## 업무 규칙 (Business Decisions)

**등록과 수집**

- 관리자만 작품을 등록, 수정, 삭제한다. (C01, [#10], [#40])
- 직접 등록한 작품은 수집처가 `ADMIN`이고 외부 ID가 없다. 나중에 수집된 작품과 겹치면 관리자가 하나를 삭제한다. (C01, [#10], [Miro v4 검토])
- 관리자가 입력하는 제목은 1~100자, 설명은 1~1,000자, 태그는 하나에 100자까지다. 썸네일을 생략하면 기본 이미지를 보여준다. (C01, [#10])
- 썸네일이 없으면 DB는 비워 두고, 응답할 때 서버가 기본 이미지 주소(`DefaultImage.THUMBNAIL_URL`)를 채운다. #6에서 정했고 팀 확인을 받는 중이다. (C01, [#6], [#9], [#10])
- 직접 올리는 썸네일의 형식과 크기, 이전 파일을 지우는 규칙은 [프로필 사진](./user.md#업무-규칙-business-decisions)과 같다. (C01, [#6], [#10])
- 수집처, 유형, 외부 ID가 같으면 같은 작품이다. 매일 자정에 갱신하고 새 작품만 추가한다. (C02, [#24])
- 관리자가 고친 작품은 작품 전체를 자동 갱신에서 뺀다. 제목만 고쳤어도 설명까지 그대로 둔다. (C02, [#10], [#24], [Miro v4 검토])
- 관리자가 삭제한 작품은 다시 만들지 않는다. 그래서 행을 남기고 배치로 지우지 않는다. (C02, [#24], [#40])
- 수집처에서 사라진 작품은 그대로 두고 계속 보여준다. (C02, [#24])

**삭제**

- 작품을 삭제하면 그 작품의 리뷰와 플레이리스트도 숨긴다. (C01, [#40])
- 그 작품의 열린 방을 모두 `CONTENT_DELETED`로 끝낸다. (C01, W06, [#40])
- **(제안)** 방 종료가 실패하면 다시 시도한다. (C01, W06, [#40], [노션 v4])
- 삭제한 작품으로 플레이리스트, 리뷰, 방을 만들 수 없다. (C01, [#21], [#23], [#32], [#40])
- 작품 삭제로 사라진 플레이리스트는 작성자에게 알리지 않는다. (S04, [#40])

**탐색**

- 유형으로 거르고 제목, 설명, 태그로 찾는다. 영문 대소문자를 구분하지 않는다. (C03, [#9])
- 최신순과 평점순만 제공한다. 인기순은 없다. 리뷰가 없는 작품도 평점순에 나온다. (C03, [#9], [Miro v4 검토])
- 상세를 여는 것만으로는 시청 인원과 프로필이 바뀌지 않는다. (C05, [#9])
- (심화) 검색을 Elasticsearch로 바꾼다. 요청과 응답 형식은 그대로 둔다. (C03, [#42], [#43])

**리뷰와 평점**

- 회원은 작품마다 리뷰를 하나만 쓴다. (C04, [#21])
- 본문(1~1,000자, 공백만은 안 됨)과 1~5점 정수 평점이 모두 필요하다. (C04, [#21])
- 작성자와 관리자만 고치고 지운다. (C04, [#21])
- 직접 지운 리뷰는 행을 삭제하므로 다시 쓸 수 있다. 작품 삭제로 사라진 리뷰만 숨긴다. (C04, [#21], [Miro v4 검토])
- 리뷰를 등록, 수정, 삭제할 때 작품의 평점 합계와 리뷰 수를 같은 트랜잭션에서 고친다. (C04, [#21])

## 나가는 것 (Outbound Communication)

| 받는 쪽 | 종류 | 내용 |
|---|---|---|
| [플레이리스트](./playlist.md) | 사건 | 작품이 삭제됨 (`ContentDeletedEvent`). 받은 쪽이 플레이리스트를 숨긴다. |
| [시청룸](./watch.md) | 사건 | 작품이 삭제됨 (`ContentDeletedEvent`). 받은 쪽이 방을 끝낸다. |
| [시청룸](./watch.md) | 조회 | 작품 카드에 보여줄 시청 인원 `watcherCount`. 조회할 때의 값이다. |
| TMDB, The Sports DB | 조회 | 새 작품과 바뀐 정보 |

작품이 다른 모듈을 직접 부르지 않고 사건으로 알리는 이유는 [아키텍처](../architecture.md)의 ‘작품 삭제 처리’에 있다.

## 전제 (Assumptions)

맞지 않게 되면 설계를 다시 봐야 하는 것들이다.

- 작품 정보는 하루에 한 번만 갱신해도 된다. (C02, [#24])
- 등록한 작품과 수집한 작품이 겹치면 관리자가 직접 정리한다. 자주 겹치면 자동으로 찾는 방법이 필요하다. (C01, [Miro v4 검토])

## 확인할 지표 (Verification Metrics, 제안)

- 자정 수집에서 실패한 작품 수. 많으면 수집 범위나 다시 시도하는 방법을 바꾼다.
- 작품을 삭제한 뒤 방 종료를 다시 시도한 횟수. 많으면 사건을 처리하는 방법을 다시 본다.

## 정하지 않은 것 (Open Questions)

- 플레이리스트 숨기기를 작품 삭제와 같은 트랜잭션에서 할지. 작품 엔티티가 이벤트를 발행해 처리하는 것까지는 팀이 정했고([아키텍처](../architecture.md)), 트랜잭션은 정하지 않았다. Miro의 제안은 플레이리스트는 같은 트랜잭션, 시청룸은 커밋 뒤다. ([#40], [Miro 9-3])
- 수집 범위와 건수. Miro 추천은 영화와 TV 각 500건, 축구 리그 2개다. ([#24], [Miro 10-2])
- 설명이 비었거나 제목이 100자를 넘는 수집 작품. DB 제목은 255자까지 되지만 관리자 수정 API는 100자까지만 받는다. ([#10], [#24], [Miro 10-2])
- 태그 검색 방법과 최대 개수. `tags`는 JSON이라 그냥 찾으면 대소문자를 구분한다. ([#9], [#10], [DB 안내](../db/README.md))
- `contentId` 없이 리뷰를 조회하거나 삭제된 작품의 리뷰를 조회할 때의 응답. Miro 추천은 `contentId` 필수, 삭제된 작품은 404다. ([#22], [Miro 10-2])
- 시청룸과 서로 조회하면 순환 의존이 된다. 순환이 생기면 이벤트로 처리하기로 했지만, 시청 인원처럼 바로 값을 받아야 하는 조회를 어떻게 할지는 남아 있다. ([#9], [#37], [Miro 9-3])
- 자정 수집의 기준 시간대, 실패했을 때 다시 시도하는 방법 ([#24], [노션 v4])

## 자세한 내용

[DB 안내](../db/README.md) · [API 명세](../api/openapi.json)

[#6]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/6
[#9]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/9
[#10]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/10
[#21]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/21
[#22]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/22
[#23]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/23
[#24]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/24
[#32]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/32
[#37]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/37
[#40]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/40
[#42]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/42
[#43]: https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues/43
[Miro 10-2]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694230333338
[Miro 9-3]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694227942127
[Miro v4 검토]: https://miro.com/app/board/uXjVEB8Ol1Q=/?moveToWidget=3458764694165622540
[노션 v4]: https://app.notion.com/p/v4-ea8ff2cbac808269892d01467d9394b4
