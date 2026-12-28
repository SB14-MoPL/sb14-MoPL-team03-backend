package com.sprint.mopl.content.application.dto;

import com.sprint.mopl.content.domain.Content;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ContentDetailDto(
        UUID id,
        String type,
        String title,
        String description,
        String thumbnailUrl,
        List<String> tags,
        double averageRating,
        long reviewCount,
        long watcherCount,
        Instant createdAt,
        Object myReview // 리뷰 쪽 개발할때 리팩토링 예정
        ) {
    public static ContentDetailDto from(Content content, long watcherCount) {
        return new ContentDetailDto(
                content.getId(),
                content.getType().toString(),
                content.getTitle(),
                content.getDescription(),
                content.getThumbnailUrl(),
                List.copyOf(content.getTags()),
                content.getRating(),
                content.getReviewCount(),
                watcherCount,
                content.getCreatedAt(),
                null);
    }
}
