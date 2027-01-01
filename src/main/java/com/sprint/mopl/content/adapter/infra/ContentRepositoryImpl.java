package com.sprint.mopl.content.adapter.infra;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sprint.mopl.content.application.dto.ContentSearchRequest;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.content.domain.ContentType;
import com.sprint.mopl.content.domain.QContent;
import com.sprint.mopl.content.domain.SearchScope;
import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.SortDirection;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ContentRepositoryImpl implements ContentRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    // 1. 목록 조회
    @Override
    public List<Content> searchContents(CursorRequest cursorRequest, ContentSearchRequest searchRequest) {
        QContent content = QContent.content;

        return queryFactory
                .selectFrom(content)
                .where(
                        content.deletedAt.isNull(),
                        typeEq(searchRequest.toContentType()),
                        keywordContains(searchRequest.getKeywordLike(), searchRequest.getScopeOrDefault()),
                        tagsIn(searchRequest.getTagsIn()),
                        cursorCondition(cursorRequest, searchRequest.getSortBy()))
                .orderBy(getOrderSpecifiers(searchRequest.getSortBy(), cursorRequest.sortDirection()))
                .limit(cursorRequest.limit() + 1)
                .fetch();
    }

    // 2. 전체 개수 세기
    @Override
    public long countContents(ContentSearchRequest searchRequest) {
        QContent content = QContent.content;

        Long count = queryFactory
                .select(content.count())
                .from(content)
                .where(
                        content.deletedAt.isNull(),
                        typeEq(searchRequest.toContentType()),
                        keywordContains(searchRequest.getKeywordLike(), searchRequest.getScopeOrDefault()),
                        tagsIn(searchRequest.getTagsIn()))
                .fetchOne();

        if (count == null) {
            return 0L;
        }
        return count;
    }

    // 작품 유형 조건
    private BooleanExpression typeEq(ContentType typeEqual) {
        if (typeEqual == null) {
            return null;
        }
        return QContent.content.type.eq(typeEqual);
    }

    // 검색어 조건
    private BooleanExpression keywordContains(String keyword, SearchScope scope) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        QContent content = QContent.content;
        BooleanExpression tagLike =
                Expressions.stringTemplate("CAST({0} AS char)", content.tags).containsIgnoreCase(keyword);

        BooleanExpression titleOrTag = content.title.containsIgnoreCase(keyword).or(tagLike);

        // TITLE_TAG = 제목 + 태그
        if (scope == SearchScope.TITLE_TAG) {
            return titleOrTag;
        }

        // ALL이면 제목 + 설명 + 태그 검색
        return titleOrTag.or(content.description.containsIgnoreCase(keyword));
    }

    // 태그 조건
    private BooleanExpression tagsIn(List<String> tagsIn) {
        if (tagsIn == null || tagsIn.isEmpty()) {
            return null;
        }

        return tagsIn.stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(tag -> (BooleanExpression) Expressions.booleanTemplate(
                        "function('JSON_CONTAINS', {0}, {1}) = true", QContent.content.tags, '\"' + tag + '\"'))
                .reduce(BooleanExpression::or)
                .orElse(null);
    }

    // 커서 조건
    private BooleanExpression cursorCondition(CursorRequest cursorRequest, String sortBy) {
        String cursor = cursorRequest.cursor();
        UUID idAfter = cursorRequest.idAfter();

        // 첫 페이지인 경우
        if (cursor == null || idAfter == null) {
            return null;
        }

        QContent content = QContent.content;
        boolean isDesc = (cursorRequest.sortDirection() == SortDirection.DESCENDING);

        // 평점순
        if ("rate".equals(sortBy)) {
            double cursorRate = Double.parseDouble(cursor);
            NumberExpression<Double> rating = getRatingCalculation();

            if (isDesc) {
                return rating.lt(cursorRate).or(rating.eq(cursorRate).and(content.id.lt(idAfter)));
            } else {
                return rating.gt(cursorRate).or(rating.eq(cursorRate).and(content.id.gt(idAfter)));
            }
        }

        // 최신순
        Instant cursorTime = Instant.parse(cursor);
        if (isDesc) {
            return content.createdAt
                    .lt(cursorTime)
                    .or(content.createdAt.eq(cursorTime).and(content.id.lt(idAfter)));
        } else {
            return content.createdAt
                    .gt(cursorTime)
                    .or(content.createdAt.eq(cursorTime).and(content.id.gt(idAfter)));
        }
    }

    // 정렬 기준
    private OrderSpecifier<?>[] getOrderSpecifiers(String sortBy, SortDirection direction) {
        QContent content = QContent.content;
        boolean isDesc = (direction == SortDirection.DESCENDING);

        OrderSpecifier<?> firstOrder;
        if ("rate".equals(sortBy)) {
            firstOrder = isDesc
                    ? getRatingCalculation().desc()
                    : getRatingCalculation().asc();
        } else {
            firstOrder = isDesc ? content.createdAt.desc() : content.createdAt.asc();
        }

        OrderSpecifier<?> secondOrder = isDesc ? content.id.desc() : content.id.asc();

        return new OrderSpecifier<?>[] {firstOrder, secondOrder};
    }

    // 평점 계산 (리뷰가 0개면 0점, 아니면 총점 / 리뷰수)
    private NumberExpression<Double> getRatingCalculation() {
        QContent content = QContent.content;
        return new CaseBuilder()
                .when(content.reviewCount.eq(0L))
                .then(0.0)
                .otherwise(content.ratingSum.doubleValue().divide(content.reviewCount.doubleValue()));
    }
}
