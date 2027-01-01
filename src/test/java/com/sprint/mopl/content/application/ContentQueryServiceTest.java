package com.sprint.mopl.content.application;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

import com.sprint.mopl.content.adapter.infra.ContentRepository;
import com.sprint.mopl.content.application.dto.ContentDetailDto;
import com.sprint.mopl.content.application.dto.ContentDto;
import com.sprint.mopl.content.application.dto.ContentSearchRequest;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.content.domain.ContentType;
import com.sprint.mopl.content.domain.SearchScope;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.support.IntegrationTest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class ContentQueryServiceTest {
    @Autowired
    ContentQueryService contentQueryService;

    @Autowired
    ContentRepository contentRepository;

    // content 생성 (관리자가 직접 생성)
    private Content saveContent(ContentType type, String title, String description, List<String> tags) {
        Content content = Content.createFromAdmin(type, title, description, tags, "https://example.com");
        return contentRepository.saveAndFlush(content);
    }

    // < 작품 상세 조회 >
    @Test
    @DisplayName("존재하는 작품 ID로 상세 조회하면 상세 정보를 반환한다.")
    void getContentSuccess() {
        // given
        Content saved = saveContent(ContentType.movie, "인터스텔라", "우주 탐험 영화", List.of("SF", "우주"));

        // when
        ContentDetailDto result = contentQueryService.getContent(saved.getId());

        // then
        assertThat(result.id()).isEqualTo(saved.getId());
        assertThat(result.type()).isEqualTo("movie");
        assertThat(result.title()).isEqualTo("인터스텔라");
        assertThat(result.description()).isEqualTo("우주 탐험 영화");
        assertThat(result.tags()).containsExactly("SF", "우주");
    }

    @Test
    @DisplayName("존재하지 않는 작품 ID로 상세 조회하면 예외가 발생한다.")
    void getContentNotFound() {
        // given
        UUID randomId = UUID.randomUUID();

        // when
        MoplException exception = assertThrows(MoplException.class, () -> contentQueryService.getContent(randomId));

        // then
        assertThat(exception.getErrorCode()).isEqualTo(ContentErrorCode.CONTENT_NOT_FOUND);
    }

    // < 작품 검색 & 목록 조회 >
    @Test
    @DisplayName("작품 유형(typeEqual)으로 필터링하면 해당 유형의 목록만 반환한다")
    void getContentsFilterByType() {
        // given
        saveContent(ContentType.movie, "인터스텔라", "우주 영화", List.of("SF"));
        saveContent(ContentType.tvSeries, "왕좌의 게임", "판타지 드라마", List.of("판타지"));

        ContentSearchRequest searchRequest = new ContentSearchRequest();
        searchRequest.setTypeEqual("movie");
        searchRequest.setSortBy("createdAt");
        CursorRequest cursorRequest = new CursorRequest(null, null, 10, SortDirection.DESCENDING);

        // when
        CursorPageResponse<ContentDto> result = contentQueryService.getContents(cursorRequest, searchRequest);

        // then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).title()).isEqualTo("인터스텔라");
        assertThat(result.totalCount()).isEqualTo(1L);
    }

    @Test
    @DisplayName("검색어(keywordLike)와 범위(scope)로 제목, 줄거리, 태그를 검색한다")
    void getContentsSearchByKeyword() {
        // given
        saveContent(ContentType.movie, "인셉션", "꿈속으로 들어가는 이야기", List.of("액션", "스릴러"));
        saveContent(ContentType.movie, "타이타닉", "바다 위 사랑 이야기", List.of("로맨스"));

        ContentSearchRequest searchRequest = new ContentSearchRequest();
        searchRequest.setKeywordLike("꿈속");
        searchRequest.setScope(SearchScope.ALL);
        searchRequest.setSortBy("createdAt");
        CursorRequest cursorRequest = new CursorRequest(null, null, 10, SortDirection.DESCENDING);

        // when
        CursorPageResponse<ContentDto> result = contentQueryService.getContents(cursorRequest, searchRequest);

        // then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).title()).isEqualTo("인셉션");
    }

    @Test
    @DisplayName("태그 목록(tagsIn)으로 검색하면 해당 태그를 포함한 콘텐츠만 반환한다")
    void getContentsFilterByTags() {
        // given
        saveContent(ContentType.movie, "둠스데이", "히어로 영화", List.of("액션", "SF"));
        saveContent(ContentType.movie, "호프", "개씹명작", List.of("액션"));

        ContentSearchRequest searchRequest = new ContentSearchRequest();
        searchRequest.setTagsIn(List.of("SF"));
        searchRequest.setSortBy("createdAt");
        CursorRequest cursorRequest = new CursorRequest(null, null, 10, SortDirection.DESCENDING);

        // when
        CursorPageResponse<ContentDto> result = contentQueryService.getContents(cursorRequest, searchRequest);

        // then
        assertThat(result.data()).hasSize(1);
        assertThat(result.data().get(0).title()).isEqualTo("둠스데이");
    }

    @Test
    @DisplayName("커서 기반 페이징으로 첫 페이지 조회 후 다음 페이지를 이어서 조회한다")
    void getContentsCursorPaging() {
        // given
        saveContent(ContentType.movie, "영화1", "설명1", List.of("태그1"));
        saveContent(ContentType.movie, "영화2", "설명2", List.of("태그2"));
        saveContent(ContentType.movie, "영화3", "설명3", List.of("태그3"));

        ContentSearchRequest searchRequest = new ContentSearchRequest();
        searchRequest.setSortBy("createdAt");
        CursorRequest firstPageRequest = new CursorRequest(null, null, 2, SortDirection.DESCENDING);

        // when
        CursorPageResponse<ContentDto> firstPage = contentQueryService.getContents(firstPageRequest, searchRequest);

        // then
        assertThat(firstPage.data()).hasSize(2);
        assertThat(firstPage.hasNext()).isTrue();
        assertThat(firstPage.totalCount()).isEqualTo(3L);

        // when
        CursorRequest secondPageRequest =
                new CursorRequest(firstPage.nextCursor(), firstPage.nextIdAfter(), 2, SortDirection.DESCENDING);
        CursorPageResponse<ContentDto> secondPage = contentQueryService.getContents(secondPageRequest, searchRequest);

        // then
        assertThat(secondPage.data()).hasSize(1);
        assertThat(secondPage.hasNext()).isFalse();
    }

    @Test
    @DisplayName("검색 범위가 TITLE_TAG일 때는 제목과 태그에서만 검색한다")
    void getContentsSearchByTitleTag() {
        // given
        saveContent(ContentType.movie, "매트릭스", "가상현실 이야기", List.of("SF"));
        saveContent(ContentType.movie, "타이타닉", "가상현실이 아닌 바다 이야기", List.of("로맨스"));

        ContentSearchRequest searchRequest = new ContentSearchRequest();
        searchRequest.setKeywordLike("가상현실");
        searchRequest.setScope(SearchScope.TITLE_TAG);
        searchRequest.setSortBy("createdAt");
        CursorRequest cursorRequest = new CursorRequest(null, null, 10, SortDirection.DESCENDING);

        // when
        CursorPageResponse<ContentDto> result = contentQueryService.getContents(cursorRequest, searchRequest);

        // then
        assertThat(result.data()).isEmpty();
    }

    @Test
    @DisplayName("평점순(rate)과 오름차순으로 목록 및 다음 페이지를 조회한다")
    void getContentsSortByRate() {
        // given
        saveContent(ContentType.movie, "영화A", "설명A", List.of("액션"));
        saveContent(ContentType.movie, "영화B", "설명B", List.of("액션"));

        ContentSearchRequest searchRequest = new ContentSearchRequest();
        searchRequest.setSortBy("rate");
        CursorRequest firstPageRequest = new CursorRequest(null, null, 1, SortDirection.ASCENDING);

        // when
        CursorPageResponse<ContentDto> firstPage = contentQueryService.getContents(firstPageRequest, searchRequest);

        // then & when
        assertThat(firstPage.data()).hasSize(1);
        assertThat(firstPage.hasNext()).isTrue();

        CursorRequest secondPageRequest =
                new CursorRequest(firstPage.nextCursor(), firstPage.nextIdAfter(), 1, SortDirection.ASCENDING);
        CursorPageResponse<ContentDto> secondPage = contentQueryService.getContents(secondPageRequest, searchRequest);
        assertThat(secondPage.data()).hasSize(1);
    }
}
