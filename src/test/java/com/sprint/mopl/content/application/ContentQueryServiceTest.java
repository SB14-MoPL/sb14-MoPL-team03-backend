package com.sprint.mopl.content.application;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

import com.sprint.mopl.content.adapter.infra.ContentRepository;
import com.sprint.mopl.content.application.dto.ContentDetailDto;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.content.domain.ContentType;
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
}
