package com.sprint.mopl.content.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.global.exception.MoplException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReviewTest {

    private final UUID contentId = UUID.randomUUID();
    private final UUID authorId = UUID.randomUUID();

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    @DisplayName("평점이 1~5점을 벗어나면 만들 수 없다")
    void rejectsInvalidRating(int rating) {
        assertThatThrownBy(() -> Review.create(contentId, authorId, rating, "좋아요"))
                .isInstanceOf(MoplException.class)
                .extracting("errorCode")
                .isEqualTo(ContentErrorCode.INVALID_RATING);
    }

    @Test
    @DisplayName("내용이 비었거나 1,000자를 넘으면 만들 수 없다")
    void rejectsInvalidBody() {
        assertThatThrownBy(() -> Review.create(contentId, authorId, 5, " "))
                .extracting("errorCode")
                .isEqualTo(ContentErrorCode.INVALID_REVIEW_BODY);
        assertThatThrownBy(() -> Review.create(contentId, authorId, 5, "a".repeat(1001)))
                .extracting("errorCode")
                .isEqualTo(ContentErrorCode.INVALID_REVIEW_BODY);
        assertThatCode(() -> Review.create(contentId, authorId, 5, "a".repeat(1000)))
                .doesNotThrowAnyException();
    }
}
