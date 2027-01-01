package com.sprint.mopl.content.adapter.web;

import com.sprint.mopl.content.application.ContentQueryService;
import com.sprint.mopl.content.application.dto.ContentDetailDto;
import com.sprint.mopl.content.application.dto.ContentDto;
import com.sprint.mopl.content.application.dto.ContentSearchRequest;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "작품")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/contents")
public class ContentController {
    private final ContentQueryService contentQueryService;

    // 작품 상세 조회
    @GetMapping("/{contentId}")
    @ResponseStatus(HttpStatus.OK)
    public ContentDetailDto getContent(@PathVariable UUID contentId) {
        return contentQueryService.getContent(contentId);
    }

    // 작품 목록 조회
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public CursorPageResponse<ContentDto> getContents(
            @Valid @ModelAttribute CursorRequest cursorRequest,
            @Valid @ModelAttribute ContentSearchRequest searchRequest) {
        return contentQueryService.getContents(cursorRequest, searchRequest);
    }
}
