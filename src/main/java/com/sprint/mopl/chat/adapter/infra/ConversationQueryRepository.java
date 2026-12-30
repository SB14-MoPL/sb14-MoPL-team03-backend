package com.sprint.mopl.chat.adapter.infra;

import static com.sprint.mopl.chat.domain.QConversation.conversation;
import static com.sprint.mopl.chat.domain.QConversationRead.conversationRead;

import com.querydsl.core.types.ConstructorExpression;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.JPQLSubQuery;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sprint.mopl.chat.application.dto.ChatMemberView;
import com.sprint.mopl.chat.application.dto.ConversationCursor;
import com.sprint.mopl.chat.application.dto.ConversationView;
import com.sprint.mopl.chat.application.dto.DirectMessageView;
import com.sprint.mopl.chat.domain.QDirectMessage;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.user.domain.QUser;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 내 대화방 조회. 상대 이름과 사진, 마지막 쪽지, 안 읽음 여부를 쿼리 한 번으로 가져온다.
 *
 * <p>목록은 마지막 쪽지 시각 순이고 같으면 ID 순이다.
 */
@Repository
@RequiredArgsConstructor
public class ConversationQueryRepository {

    private static final QUser me = new QUser("me");
    private static final QUser partner = new QUser("partner");
    private static final QDirectMessage lastMessage = new QDirectMessage("lastMessage");
    private static final QDirectMessage lastRead = new QDirectMessage("lastRead");

    private final JPAQueryFactory queryFactory;

    /**
     * 커서 다음 대화방부터 {@code size}개를 조회한다.
     *
     * @param partnerName 상대 이름에 들어 있는 글자. null이면 모두 조회한다.
     */
    public List<ConversationView> findPage(
            UUID myId, String partnerName, ConversationCursor cursor, int size, SortDirection direction) {
        boolean ascending = direction == SortDirection.ASCENDING;
        return selectMyConversations(myId)
                .where(partnerNameContains(partnerName), afterCursor(cursor, ascending))
                .orderBy(
                        ascending ? conversation.lastMessageAt.asc() : conversation.lastMessageAt.desc(),
                        ascending ? conversation.id.asc() : conversation.id.desc())
                .limit(size)
                .fetch();
    }

    public long count(UUID myId, String partnerName) {
        return queryFactory
                .select(conversation.count())
                .from(conversation)
                .join(partner)
                .on(isPartnerOf(myId))
                .where(isMine(myId), partnerNameContains(partnerName))
                .fetchOne();
    }

    /** 내가 들어 있지 않은 대화방이면 비어 있다. */
    public Optional<ConversationView> findById(UUID myId, UUID conversationId) {
        return Optional.ofNullable(selectMyConversations(myId)
                .where(conversation.id.eq(conversationId))
                .fetchOne());
    }

    public Optional<ConversationView> findByPartnerId(UUID myId, UUID partnerId) {
        return Optional.ofNullable(
                selectMyConversations(myId).where(partner.id.eq(partnerId)).fetchOne());
    }

    private JPAQuery<ConversationView> selectMyConversations(UUID myId) {
        return queryFactory
                .select(Projections.constructor(
                        ConversationView.class,
                        conversation.id,
                        memberView(me),
                        memberView(partner),
                        Projections.constructor(
                                DirectMessageView.class,
                                lastMessage.id,
                                lastMessage.conversationId,
                                lastMessage.senderId,
                                lastMessage.body,
                                lastMessage.createdAt),
                        conversation.lastMessageAt,
                        conversationRead.lastReadId,
                        hasUnread(myId)))
                .from(conversation)
                .join(me)
                .on(me.id.eq(myId))
                .join(partner)
                .on(isPartnerOf(myId))
                .join(lastMessage)
                .on(lastMessage.seq.eq(lastSeqInConversation()))
                .leftJoin(conversationRead)
                .on(conversationRead.conversationId.eq(conversation.id), conversationRead.userId.eq(myId))
                .leftJoin(lastRead)
                .on(lastRead.id.eq(conversationRead.lastReadId))
                .where(isMine(myId));
    }

    private ConstructorExpression<ChatMemberView> memberView(QUser user) {
        return Projections.constructor(ChatMemberView.class, user.id, user.name, user.profileImageUrl);
    }

    private BooleanExpression isMine(UUID myId) {
        return conversation.userLow.eq(myId).or(conversation.userHigh.eq(myId));
    }

    /** 대화방의 두 회원 중 내가 아닌 쪽 */
    private BooleanExpression isPartnerOf(UUID myId) {
        return partner.id.eq(new CaseBuilder()
                .when(conversation.userLow.eq(myId))
                .then(conversation.userHigh)
                .otherwise(conversation.userLow));
    }

    private JPQLSubQuery<Long> lastSeqInConversation() {
        QDirectMessage message = new QDirectMessage("message");
        return JPAExpressions.select(message.seq.max()).from(message).where(message.conversationId.eq(conversation.id));
    }

    /** 상대가 보낸 쪽지 중 내가 마지막으로 읽은 것보다 뒤에 온 것이 있는지. 읽은 적이 없으면 처음부터 본다. */
    private BooleanExpression hasUnread(UUID myId) {
        QDirectMessage unread = new QDirectMessage("unread");
        return JPAExpressions.selectOne()
                .from(unread)
                .where(
                        unread.conversationId.eq(conversation.id),
                        unread.senderId.ne(myId),
                        unread.seq.gt(lastRead.seq.coalesce(0L)))
                .exists();
    }

    private BooleanExpression partnerNameContains(String partnerName) {
        return partnerName == null ? null : partner.name.contains(partnerName);
    }

    private BooleanExpression afterCursor(ConversationCursor cursor, boolean ascending) {
        if (cursor.isFirst()) {
            return null;
        }
        BooleanExpression sameTime = conversation.lastMessageAt.eq(cursor.lastMessageAt());
        return ascending
                ? conversation
                        .lastMessageAt
                        .gt(cursor.lastMessageAt())
                        .or(sameTime.and(conversation.id.gt(cursor.id())))
                : conversation
                        .lastMessageAt
                        .lt(cursor.lastMessageAt())
                        .or(sameTime.and(conversation.id.lt(cursor.id())));
    }
}
