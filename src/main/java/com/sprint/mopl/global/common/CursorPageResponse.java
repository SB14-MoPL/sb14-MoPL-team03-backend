package com.sprint.mopl.global.common;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/** MoPL OpenAPI 커서 페이지네이션 공통 응답. */
public record CursorPageResponse<T>(
        List<T> data,
        String nextCursor,
        UUID nextIdAfter,
        boolean hasNext,
        long totalCount,
        String sortBy,
        SortDirection sortDirection) {

    /** {@code limit + 1}개를 조회한 결과를 넘기면 다음 페이지 여부와 커서를 계산한다. */
    public static <T> CursorPageResponse<T> of(
            List<T> fetched,
            int limit,
            long totalCount,
            Function<T, String> cursorOf,
            Function<T, UUID> idOf,
            String sortBy,
            SortDirection sortDirection) {
        boolean hasNext = fetched.size() > limit;
        List<T> data = List.copyOf(hasNext ? fetched.subList(0, limit) : fetched);
        T last = (hasNext && !data.isEmpty()) ? data.get(data.size() - 1) : null;

        return new CursorPageResponse<>(
                data,
                last == null ? null : cursorOf.apply(last),
                last == null ? null : idOf.apply(last),
                hasNext,
                totalCount,
                sortBy,
                sortDirection);
    }

    /** 커서와 개수는 그대로 두고 목록의 각 항목만 바꾼다. */
    public <R> CursorPageResponse<R> map(Function<T, R> mapper) {
        return new CursorPageResponse<>(
                data.stream().map(mapper).toList(),
                nextCursor,
                nextIdAfter,
                hasNext,
                totalCount,
                sortBy,
                sortDirection);
    }
}
