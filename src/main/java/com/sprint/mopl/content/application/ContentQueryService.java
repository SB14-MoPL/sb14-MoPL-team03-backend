package com.sprint.mopl.content.application;

import com.sprint.mopl.content.adapter.infra.ContentRepository;
import com.sprint.mopl.content.api.port.ContentQueryPort;
import com.sprint.mopl.content.application.dto.ContentDetailDto;
import com.sprint.mopl.content.application.dto.ContentDto;
import com.sprint.mopl.content.application.dto.ContentSearchRequest;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentQueryService implements ContentQueryPort {
    private final ContentRepository contentRepository;

    @Override
    public ContentDetailDto getContent(UUID contentId) {
        log.info("콘텐츠 단건 상세 조회 - contentId: {}", contentId);
        Content content = contentRepository
                .findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 작품입니다."));

        long watcherCount = 0L; // 나중에 리펙토링 예정
        return ContentDetailDto.from(content, watcherCount);
    }

    @Override
    public CursorPageResponse<ContentDto> getContents(CursorRequest cursorRequest, ContentSearchRequest searchRequest) {
        log.info(
                "콘텐츠 목록 조회 - typeEqual: {}, keywordLike: {}, sortBy: {}",
                searchRequest.getTypeEqual(),
                searchRequest.getKeywordLike(),
                searchRequest.getSortBy());

        List<Content> contents = contentRepository.searchContents(cursorRequest, searchRequest);
        long totalCount = contentRepository.countContents(searchRequest);

        List<ContentDto> dtoList =
                contents.stream().map(content -> ContentDto.from(content, 0L)).toList();

        return CursorPageResponse.of(
                dtoList,
                cursorRequest.limit(),
                totalCount,
                dto -> getCursorValue(dto, searchRequest.getSortBy()),
                dto -> dto.id(),
                searchRequest.getSortBy(),
                cursorRequest.sortDirection());
    }

    private String getCursorValue(ContentDto dto, String sortBy) {
        if ("rate".equals(sortBy)) {
            return String.valueOf(dto.averageRating());
        }
        return dto.createdAt().toString();
    }
}
