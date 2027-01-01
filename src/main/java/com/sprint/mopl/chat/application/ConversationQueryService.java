package com.sprint.mopl.chat.application;

import com.sprint.mopl.chat.adapter.infra.ConversationQueryRepository;
import com.sprint.mopl.chat.application.dto.ConversationCursor;
import com.sprint.mopl.chat.application.dto.ConversationView;
import com.sprint.mopl.chat.domain.ChatErrorCode;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.exception.MoplException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConversationQueryService {

    /** API 명세의 고정 값. 실제 정렬 기준은 마지막 쪽지 시각이다. => 실제로 사용되지는 않지만 커서 페이지네이션 통일성을 위해 넣어진 값*/
    private static final String SORT_BY = "createdAt";

    private final ConversationQueryRepository conversationQueryRepository;

    /** @param partnerName 상대 이름에 들어 있는 글자. null이면 모두 조회한다. */
    public CursorPageResponse<ConversationView> getMyConversations(
            UUID myId, String partnerName, CursorRequest request) {
        // 1. 커서 다음 대화방을 가져온다 — 다음 페이지가 있는지 보려고 하나 더 가져온다. 잘못된 커서는 ConversationCursor가 거절한다
        ConversationCursor cursor = ConversationCursor.from(request);
        List<ConversationView> conversations = conversationQueryRepository.findPage(
                myId, partnerName, cursor, request.limit() + 1, request.sortDirection());

        // 2. 같은 조건의 전체 개수를 센다
        long totalCount = conversationQueryRepository.count(myId, partnerName);

        return CursorPageResponse.of(
                conversations,
                request.limit(),
                totalCount,
                conversation -> conversation.lastMessageAt().toString(),
                ConversationView::id,
                SORT_BY,
                request.sortDirection());
    }

    /** 내가 들어 있지 않은 대화방은 없는 대화방과 똑같이 거절한다. */
    public ConversationView getMyConversation(UUID myId, UUID conversationId) {
        return conversationQueryRepository
                .findById(myId, conversationId)
                .orElseThrow(() -> new MoplException(ChatErrorCode.CONVERSATION_NOT_FOUND));
    }

    /** 상대와 나눈 대화를 찾는다. 없어도 대화방을 만들지 않는다. */
    public Optional<ConversationView> findMyConversationWith(UUID myId, UUID partnerId) {
        return conversationQueryRepository.findByPartnerId(myId, partnerId);
    }
}
