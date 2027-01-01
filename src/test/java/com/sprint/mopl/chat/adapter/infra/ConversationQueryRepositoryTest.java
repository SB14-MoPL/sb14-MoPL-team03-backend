package com.sprint.mopl.chat.adapter.infra;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.chat.application.dto.ConversationCursor;
import com.sprint.mopl.chat.application.dto.ConversationView;
import com.sprint.mopl.chat.domain.Conversation;
import com.sprint.mopl.chat.domain.ConversationRead;
import com.sprint.mopl.chat.domain.DirectMessage;
import com.sprint.mopl.global.common.SortDirection;
import com.sprint.mopl.support.IntegrationTest;
import com.sprint.mopl.user.domain.User;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class ConversationQueryRepositoryTest {

    private static final Instant BASE = Instant.parse("2026-12-30T00:00:00.123456Z");

    @Autowired
    ConversationQueryRepository conversationQueryRepository;

    @Autowired
    EntityManager entityManager;

    private UUID woody;
    private UUID buzz;
    private UUID jessie;

    @BeforeEach
    void setUp() {
        woody = saveUser("우디");
        buzz = saveUser("버즈");
        jessie = saveUser("제시");
    }

    @ParameterizedTest
    @EnumSource(SortDirection.class)
    @DisplayName("마지막 쪽지 시각이 같은 대화방이 있어도 빠지거나 겹치지 않게 이어 조회하고 남의 대화방은 제외한다")
    void findPageContinuesWithoutGapOrDuplicate(SortDirection direction) {
        // 먼저 저장한 대화방의 ID가 더 작다.
        List<UUID> expected = new ArrayList<>(List.of(
                startConversation(woody, buzz, BASE.minusSeconds(1)),
                startConversation(jessie, woody, BASE),
                startConversation(woody, saveUser("렉스"), BASE),
                startConversation(woody, saveUser("슬링키"), BASE),
                startConversation(woody, saveUser("포테토"), BASE.plusSeconds(1))));
        startConversation(buzz, jessie, BASE);
        if (direction == SortDirection.DESCENDING) {
            expected = expected.reversed();
        }

        List<UUID> found = new ArrayList<>();
        List<ConversationView> page =
                conversationQueryRepository.findPage(woody, null, ConversationCursor.FIRST, 2, direction);
        while (!page.isEmpty()) {
            page.forEach(view -> found.add(view.id()));
            ConversationView last = page.getLast();
            page = conversationQueryRepository.findPage(
                    woody, null, new ConversationCursor(last.lastMessageAt(), last.id()), 2, direction);
        }

        assertThat(found).containsExactlyElementsOf(expected);
        assertThat(conversationQueryRepository.count(woody, null)).isEqualTo(5);
    }

    @Test
    @DisplayName("상대 이름으로 찾고, %와 _는 글자 그대로 찾는다")
    void findByPartnerName() {
        startConversation(woody, buzz, BASE);
        UUID withPercent = startConversation(woody, saveUser("100%버즈"), BASE);

        assertThat(findIds(woody, "버즈")).hasSize(2);
        assertThat(findIds(woody, "%")).containsExactly(withPercent);
        assertThat(findIds(woody, "우디")).isEmpty();
        assertThat(conversationQueryRepository.count(woody, "%")).isEqualTo(1);
    }

    @Test
    @DisplayName("상대와 마지막 쪽지를 보는 사람에 맞게 담는다")
    void showPartnerAndLastMessage() {
        UUID conversationId = startConversation(woody, buzz, BASE);
        UUID replyId = send(conversationId, buzz, "반가워");

        ConversationView woodyView = find(woody, conversationId);
        ConversationView buzzView = find(buzz, conversationId);

        assertThat(woodyView.partner().name()).isEqualTo("버즈");
        assertThat(buzzView.partner().name()).isEqualTo("우디");
        assertThat(woodyView.lastMessage().id()).isEqualTo(replyId);
        assertThat(woodyView.lastMessageSender().name()).isEqualTo("버즈");
        assertThat(woodyView.lastMessageReceiver().name()).isEqualTo("우디");
        assertThat(buzzView.lastMessageSender().name()).isEqualTo("버즈");
    }

    @Test
    @DisplayName("상대가 보낸 쪽지를 읽기 전까지만 안 읽음이고, 내가 보낸 쪽지는 세지 않는다")
    void hasUnreadOnlyForReceivedMessages() {
        UUID conversationId = startConversation(woody, buzz, BASE);
        assertThat(find(woody, conversationId).hasUnread()).isFalse();
        assertThat(find(buzz, conversationId).hasUnread()).isTrue();

        UUID replyId = send(conversationId, buzz, "반가워");
        entityManager.persist(ConversationRead.create(conversationId, woody, replyId, BASE));
        send(conversationId, woody, "뭐 해?");
        assertThat(find(woody, conversationId).hasUnread()).isFalse();
        assertThat(find(woody, conversationId).lastReadMessageId()).isEqualTo(replyId);
        assertThat(find(buzz, conversationId).lastReadMessageId()).isNull();

        send(conversationId, buzz, "영화 봐");
        assertThat(find(woody, conversationId).hasUnread()).isTrue();
    }

    @Test
    @DisplayName("내가 들어 있지 않은 대화방과 시작하지 않은 대화는 조회되지 않는다")
    void hideOthersConversation() {
        UUID conversationId = startConversation(woody, buzz, BASE);

        assertThat(conversationQueryRepository.findById(jessie, conversationId)).isEmpty();
        assertThat(conversationQueryRepository.findByPartnerId(woody, jessie)).isEmpty();
        assertThat(conversationQueryRepository.findByPartnerId(buzz, woody))
                .hasValueSatisfying(view -> assertThat(view.id()).isEqualTo(conversationId));
    }

    private ConversationView find(UUID myId, UUID conversationId) {
        return conversationQueryRepository.findById(myId, conversationId).orElseThrow();
    }

    private List<UUID> findIds(UUID myId, String partnerName) {
        return conversationQueryRepository
                .findPage(myId, partnerName, ConversationCursor.FIRST, 10, SortDirection.DESCENDING)
                .stream()
                .map(ConversationView::id)
                .toList();
    }

    private UUID saveUser(String name) {
        User user = User.create(UUID.randomUUID() + "@example.com", name, null);
        entityManager.persist(user);
        return user.getId();
    }

    /** 대화방을 만들고 첫 쪽지를 보낸다. */
    private UUID startConversation(UUID senderId, UUID receiverId, Instant sentAt) {
        Conversation conversation = Conversation.create(senderId, receiverId);
        conversation.updateLastMessageAt(sentAt);
        entityManager.persist(conversation);
        send(conversation.getId(), senderId, "안녕");
        return conversation.getId();
    }

    private UUID send(UUID conversationId, UUID senderId, String body) {
        DirectMessage message = DirectMessage.create(conversationId, senderId, body);
        entityManager.persist(message);
        entityManager.flush();
        return message.getId();
    }
}
