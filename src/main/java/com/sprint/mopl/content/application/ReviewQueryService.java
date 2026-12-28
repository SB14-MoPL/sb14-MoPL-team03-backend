package com.sprint.mopl.content.application;

import com.sprint.mopl.content.adapter.infra.ContentQueryRepository;
import com.sprint.mopl.content.application.dto.ReviewView;
import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.global.exception.MoplException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewQueryService {

    private final ContentQueryRepository contentQueryRepository;

    public ReviewView getReview(UUID reviewId) {
        return contentQueryRepository
                .findReview(reviewId)
                .orElseThrow(() -> new MoplException(ContentErrorCode.REVIEW_NOT_FOUND));
    }
}
