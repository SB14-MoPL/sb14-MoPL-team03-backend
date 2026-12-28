package com.sprint.mopl.content.application;

import com.sprint.mopl.content.adapter.infra.ContentRepository;
import com.sprint.mopl.content.api.port.ContentQueryPort;
import com.sprint.mopl.content.application.dto.ContentDetailDto;
import com.sprint.mopl.content.domain.Content;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentQueryService implements ContentQueryPort {
    private final ContentRepository contentRepository;

    @Override
    public ContentDetailDto getContent(UUID contentId) {
        Content content = contentRepository
                .findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 작품입니다."));

        long watcherCount = 0L;
        return ContentDetailDto.from(content, watcherCount);
    }
}
