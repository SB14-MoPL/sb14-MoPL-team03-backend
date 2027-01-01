package com.sprint.mopl.content.adapter.web.dto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mopl.content.adapter.infra.ContentRepository;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.content.domain.ContentType;
import com.sprint.mopl.support.IntegrationTest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class ContentControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ContentRepository contentRepository;

    @Test
    @WithMockUser
    @DisplayName("콘텐츠 상세 조회 API 호출 시 200 OK와 상세 정보를 반환한다")
    void getContentSuccess() throws Exception {
        // given
        Content content = Content.createFromAdmin(
                ContentType.movie, "인터스텔라", "우주 탐험 영화", List.of("SF", "우주"), "https://example.com");
        Content savedContent = contentRepository.saveAndFlush(content);

        // when & then
        mockMvc.perform(get("/api/contents/{contentId}", savedContent.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedContent.getId().toString()))
                .andExpect(jsonPath("$.title").value("인터스텔라"))
                .andExpect(jsonPath("$.type").value("movie"));
    }

    @Test
    @WithMockUser
    @DisplayName("콘텐츠 목록 조회 API 호출 시 200 OK와 목록을 반환한다")
    void getContentsSuccess() throws Exception {
        // given
        Content content =
                Content.createFromAdmin(ContentType.movie, "인셉션", "꿈속 이야기", List.of("액션"), "https://example.com");
        contentRepository.saveAndFlush(content);

        // when & then
        mockMvc.perform(get("/api/contents")
                        .param("sortBy", "createdAt")
                        .param("sortDirection", "DESCENDING")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("인셉션"))
                .andExpect(jsonPath("$.totalCount").value(1));
    }

    @Test
    @WithMockUser
    @DisplayName("없는 콘텐츠 ID로 조회하면 404 에러를 반환한다")
    void getContentNotFound() throws Exception {
        UUID notExistId = UUID.randomUUID();

        mockMvc.perform(get("/api/contents/{contentId}", notExistId)).andExpect(status().isNotFound());
    }
}
