package com.sprint.mopl.content.application.dto;

import com.sprint.mopl.content.domain.ContentType;
import com.sprint.mopl.content.domain.SearchScope;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContentSearchRequest {
    private String typeEqual; // 카테고리 필터 "movie", "tvSeries", "sport" (안 누르면 null → 전체 조회)

    private String keywordLike; // 검색어

    private List<String> tagsIn; // 태그 필터

    @NotBlank
    private String sortBy; // 정렬 기준

    private SearchScope scope; // 검색 범위

    public SearchScope getScopeOrDefault() {
        return (scope != null) ? scope : SearchScope.ALL;
    }

    public ContentType toContentType() {
        if (typeEqual == null || typeEqual.isBlank()) {
            return null;
        }
        return switch (typeEqual) {
            case "movie", "MOVIE" -> ContentType.movie;
            case "tvSeries", "TV_SERIES" -> ContentType.tvSeries;
            case "sport", "SPORT" -> ContentType.sport;
            default -> throw new IllegalArgumentException("지원하지 않는 콘텐츠 타입입니다.");
        };
    }
}
