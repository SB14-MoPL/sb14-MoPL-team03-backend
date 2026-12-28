package com.sprint.mopl.content.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.content.api.event.ContentDeletedEvent;
import com.sprint.mopl.content.api.port.ContentCommandPort;
import com.sprint.mopl.content.api.port.ContentQueryPort;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.content.domain.ContentErrorCode;
import com.sprint.mopl.content.domain.ContentRepository;
import com.sprint.mopl.content.domain.ContentType;
import com.sprint.mopl.content.domain.ReviewRepository;
import com.sprint.mopl.global.exception.ErrorCode;
import com.sprint.mopl.support.IntegrationTest;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
@RecordApplicationEvents
class ContentModuleTest {

    @Autowired
    ContentCommandPort contentCommandPort;

    @Autowired
    ContentQueryPort contentQueryPort;

    @Autowired
    ReviewCommandService reviewCommandService;

    @Autowired
    ReviewQueryService reviewQueryService;

    @Autowired
    ContentRepository contentRepository;

    @Autowired
    ReviewRepository reviewRepository;

    @Autowired
    ApplicationEvents events;

    private final UUID authorId = UUID.randomUUID();
    private UUID contentId;

    @BeforeEach
    void setUp() {
        contentId = contentRepository
                .saveAndFlush(Content.create(ContentType.TV_SERIES, "작품", "설명", List.of("드라마"), null))
                .getId();
    }

    @Test
    @DisplayName("Port로 작품 요약을 조회한다")
    void getSummary() {
        var summary = contentQueryPort.getSummary(contentId);

        assertThat(summary.title()).isEqualTo("작품");
        assertThat(summary.type()).isEqualTo("tvSeries");
    }

    @Test
    @DisplayName("리뷰를 등록하면 평점 집계가 바뀌고 작품 제목과 함께 조회된다")
    void createReview() {
        UUID reviewId = reviewCommandService.create(contentId, authorId, 4, "재밌어요");

        assertRating(4, 1);
        assertThat(reviewQueryService.getReview(reviewId).contentTitle()).isEqualTo("작품");
        assertThat(contentRepository.findById(contentId).orElseThrow().getTags())
                .containsExactly("드라마");
    }

    @Test
    @DisplayName("한 작품에 리뷰를 두 번 쓸 수 없다")
    void rejectsDuplicateReview() {
        reviewCommandService.create(contentId, authorId, 4, "재밌어요");

        assertErrorCode(
                () -> reviewCommandService.create(contentId, authorId, 5, "또 써요"),
                ContentErrorCode.REVIEW_ALREADY_EXISTS);
    }

    @Test
    @DisplayName("작성자가 리뷰를 지우면 집계에서 빠지고 다시 쓸 수 있다")
    void deleteReview() {
        UUID reviewId = reviewCommandService.create(contentId, authorId, 4, "재밌어요");

        reviewCommandService.delete(reviewId, authorId);

        assertRating(0, 0);
        assertThat(reviewRepository.existsById(reviewId)).isFalse();
        reviewCommandService.create(contentId, authorId, 5, "다시 써요");
        assertRating(5, 1);
    }

    @Test
    @DisplayName("다른 회원의 리뷰는 지울 수 없다")
    void rejectsDeletingOthersReview() {
        UUID reviewId = reviewCommandService.create(contentId, authorId, 4, "재밌어요");

        assertErrorCode(
                () -> reviewCommandService.delete(reviewId, UUID.randomUUID()), ContentErrorCode.REVIEW_FORBIDDEN);
    }

    @Test
    @DisplayName("작품을 삭제하면 리뷰를 숨기고 이벤트를 한 번 발행한다")
    void deleteContent() {
        UUID reviewId = reviewCommandService.create(contentId, authorId, 4, "재밌어요");

        contentCommandPort.delete(contentId);

        assertThat(events.stream(ContentDeletedEvent.class)).containsExactly(new ContentDeletedEvent(contentId));
        assertThat(reviewRepository.findById(reviewId).orElseThrow().getDeletedAt())
                .isNotNull();
        assertErrorCode(() -> contentQueryPort.getSummary(contentId), ContentErrorCode.CONTENT_NOT_FOUND);
        assertErrorCode(() -> reviewQueryService.getReview(reviewId), ContentErrorCode.REVIEW_NOT_FOUND);
        assertErrorCode(
                () -> reviewCommandService.create(contentId, UUID.randomUUID(), 5, "늦었어요"),
                ContentErrorCode.CONTENT_NOT_FOUND);
    }

    private void assertRating(long ratingSum, long reviewCount) {
        Content content = contentRepository.findById(contentId).orElseThrow();
        assertThat(content.getRatingSum()).isEqualTo(ratingSum);
        assertThat(content.getReviewCount()).isEqualTo(reviewCount);
    }

    private void assertErrorCode(ThrowingCallable callable, ErrorCode expected) {
        assertThatThrownBy(callable).extracting("errorCode").isEqualTo(expected);
    }
}
