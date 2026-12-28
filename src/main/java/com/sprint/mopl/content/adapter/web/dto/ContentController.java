package com.sprint.mopl.content.adapter.web.dto;

import com.sprint.mopl.content.application.ContentQueryService;
import com.sprint.mopl.content.application.dto.ContentDetailDto;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/contents")
public class ContentController {
    private final ContentQueryService contentQueryService;

    @GetMapping("/{contentId}")
    @ResponseStatus(HttpStatus.OK)
    public ContentDetailDto getContent(@PathVariable UUID contentId) {
        return contentQueryService.getContent(contentId);
    }
}
