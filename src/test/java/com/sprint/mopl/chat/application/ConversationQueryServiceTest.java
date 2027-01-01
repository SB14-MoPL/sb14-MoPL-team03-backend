package com.sprint.mopl.chat.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.chat.application.dto.ConversationView;
import com.sprint.mopl.chat.domain.ChatErrorCode;
import com.sprint.mopl.chat.domain.Conversation;
import com.sprint.mopl.chat.domain.ConversationRepository;
import com.sprint.mopl.chat.domain.DirectMessage;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.global.exception.CommonErrorCode;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class ConversationQueryServiceTest {

    private static final Instant BASE = Instant.parse("2026-12-30T00:00:00.123456Z");

    @Autowired
    ConversationQueryService conversationQueryService;

    @Autowired
    ConversationRepository conversationRepository;

    @Autowired
    EntityManager entityManager;

    private UUID woody;
    private UUID buzz;

    @BeforeEach
    void setUp() {
        woody = saveUser("우디");
        buzz = saveUser("버즈");
    }

    @Test
    @DisplayName("최근에 쪽지를 나눈 대화방부터 주고, 응답의 커서로 다음 페이지를 이어 받는다")
    void getMyConversationsWithNextCursor() {
        UUID oldest = startConversation(woody, buzz, BASE);
        UUID middle = startConversation(woody, saveUser("제시"), BASE.plusSeconds(1));
        UUID latest = startConversation(woody, saveUser("렉스"), BASE.plusSeconds(2));

        CursorPageResponse<ConversationView> page1 = getPage(null, null);
        CursorPageResponse<ConversationView> page2 = getPage(page1.nextCursor(), page1.nextIdAfter());

        assertThat(page1.data()).extracting(ConversationView::id).containsExactly(latest, middle);
        assertThat(page1.hasNext()).isTrue();
        assertThat(page1.totalCount()).isEqualTo(3);
        assertThat(page2.data()).extracting(ConversationView::id).containsExactly(oldest);
        assertThat(page2.hasNext()).isFalse();
    }

    @Test
    @DisplayName("커서 형식이 틀리거나 두 커서 중 하나만 있으면 거절한다")
    void rejectInvalidCursor() {
        assertInvalidCursor("잘못된 값", UUID.randomUUID());
        assertInvalidCursor("+10000-01-01T00:00:00Z", UUID.randomUUID());
        assertInvalidCursor("2026-12-30T00:00:00Z", null);
        assertInvalidCursor(null, UUID.randomUUID());
    }

    @Test
    @DisplayName("내가 들어 있지 않은 대화방은 없는 대화방과 똑같이 거절한다")
    void hideOthersConversation() {
        UUID conversationId = startConversation(woody, buzz, BASE);
        UUID jessie = saveUser("제시");

        assertNotFound(jessie, conversationId);
        assertNotFound(woody, UUID.randomUUID());
    }

    @Test
    @DisplayName("대화한 적 없는 상대를 확인해도 대화방이 생기지 않는다")
    void doNotCreateConversationOnRead() {
        long before = conversationRepository.count();

        assertThat(conversationQueryService.findMyConversationWith(woody, buzz)).isEmpty();
        assertThat(conversationRepository.count()).isEqualTo(before);
    }

    private void assertInvalidCursor(String cursor, UUID idAfter) {
        assertThatThrownBy(() -> getPage(cursor, idAfter))
                .hasFieldOrPropertyWithValue("errorCode", CommonErrorCode.INVALID_REQUEST);
    }

    private void assertNotFound(UUID myId, UUID conversationId) {
        assertThatThrownBy(() -> conversationQueryService.getMyConversation(myId, conversationId))
                .hasFieldOrPropertyWithValue("errorCode", ChatErrorCode.CONVERSATION_NOT_FOUND);
    }

    private CursorPageResponse<ConversationView> getPage(String cursor, UUID idAfter) {
        return conversationQueryService.getMyConversations(
                woody, null, new CursorRequest(cursor, idAfter, 2, SortDirection.DESCENDING));
    }

    private UUID saveUser(String name) {
        User user = User.create(UUID.randomUUID() + "@example.com", name, null);
        entityManager.persist(user);
        return user.getId();
    }

    private UUID startConversation(UUID senderId, UUID receiverId, Instant sentAt) {
        Conversation conversation = Conversation.create(senderId, receiverId);
        conversation.updateLastMessageAt(sentAt);
        entityManager.persist(conversation);
        entityManager.persist(DirectMessage.create(conversation.getId(), senderId, "안녕"));
        return conversation.getId();
    }
}
