package com.sprint.mopl.content.application;

import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.content.domain.ContentRepository;
import com.sprint.mopl.content.domain.Review;
import com.sprint.mopl.content.domain.ReviewRepository;
import com.sprint.mopl.global.exception.MoplException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 다른 모듈에 공개하지 않는 서비스라 Port를 두지 않는다. */
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewCommandService {

    private final ContentRepository contentRepository;
    private final ReviewRepository reviewRepository;

    public UUID create(UUID contentId, UUID authorId, int rating, String body) {
        Review review = Review.create(contentId, authorId, rating, body);

        // 집계를 먼저 갱신해 작품 행을 잠근다. 같은 작품의 리뷰 등록과 작품 삭제가 겹쳐도 순서대로 처리된다.
        if (contentRepository.addRating(contentId, rating) == 0) {
            throw new MoplException(ContentErrorCode.CONTENT_NOT_FOUND);
        }
        if (reviewRepository.existsByContentIdAndAuthorId(contentId, authorId)) {
            throw new MoplException(ContentErrorCode.REVIEW_ALREADY_EXISTS);
        }
        return reviewRepository.save(review).getId();
    }

    /** 작성자가 직접 지운 리뷰는 행을 삭제해 다시 쓸 수 있게 한다. */
    public void delete(UUID reviewId, UUID userId) {
        Review review = reviewRepository
                .findByIdAndDeletedAtIsNull(reviewId)
                .orElseThrow(() -> new MoplException(ContentErrorCode.REVIEW_NOT_FOUND));
        review.validateAuthor(userId);

        if (contentRepository.subtractRating(review.getContentId(), review.getRating()) == 0
                || reviewRepository.deleteRow(reviewId) == 0) {
            throw new MoplException(ContentErrorCode.REVIEW_NOT_FOUND);
        }
    }
}
