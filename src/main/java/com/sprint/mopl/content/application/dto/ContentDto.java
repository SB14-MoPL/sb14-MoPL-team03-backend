package com.sprint.mopl.content.application.dto;

import com.sprint.mopl.content.domain.Content;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ContentDto(
        UUID id,
        String type,
        String title,
        String description,
        String thumbnailUrl,
        List<String> tags,
        double averageRating,
        long reviewCount,
        long watcherCount,
        Instant createdAt) {
    public static ContentDto from(Content content, long watcherCount) {
        return new ContentDto(
                content.getId(),
                content.getType().toString(),
                content.getTitle(),
                content.getDescription(),
                content.getThumbnailUrl(),
                List.copyOf(content.getTags()),
                content.getRating(),
                content.getReviewCount(),
                watcherCount,
                content.getCreatedAt());
    }
}
