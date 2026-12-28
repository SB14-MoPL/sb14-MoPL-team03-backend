package com.sprint.mopl.content.application;

import com.sprint.mopl.content.api.port.ContentCommandPort;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.content.domain.ContentRepository;
import com.sprint.mopl.content.domain.ReviewRepository;
import com.sprint.mopl.global.exception.MoplException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ContentCommandService implements ContentCommandPort {

    private final ContentRepository contentRepository;
    private final ReviewRepository reviewRepository;

    @Override
    public void delete(UUID contentId) {
        Content content = contentRepository
                .findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new MoplException(ContentErrorCode.CONTENT_NOT_FOUND));

        content.delete();
        contentRepository.save(content); // save()를 호출해야 엔티티에 쌓인 이벤트가 발행된다.
        reviewRepository.hideAllByContentId(contentId, content.getDeletedAt()); // 같은 모듈이라 직접 처리한다.
    }
}
