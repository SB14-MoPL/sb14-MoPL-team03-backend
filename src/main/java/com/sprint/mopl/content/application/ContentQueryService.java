package com.sprint.mopl.content.application;

import com.sprint.mopl.content.api.ContentSummary;
import com.sprint.mopl.content.api.port.ContentQueryPort;
import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.content.domain.ContentRepository;
import com.sprint.mopl.global.exception.MoplException;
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
    public ContentSummary getSummary(UUID contentId) {
        return contentRepository
                .findByIdAndDeletedAtIsNull(contentId)
                .map(content -> new ContentSummary(
                        content.getId(), content.getType().getValue(), content.getTitle(), content.getThumbnailUrl()))
                .orElseThrow(() -> new MoplException(ContentErrorCode.CONTENT_NOT_FOUND));
    }
}
