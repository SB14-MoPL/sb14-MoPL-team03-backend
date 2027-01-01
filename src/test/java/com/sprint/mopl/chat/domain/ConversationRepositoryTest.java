package com.sprint.mopl.chat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sprint.mopl.support.IntegrationTest;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class ConversationRepositoryTest {

    // 자바의 UUID.compareTo로 비교하면 DB와 크기 순서가 반대로 나오는 두 ID
    private static final UUID WOODY = UUID.fromString("10000000-0000-7000-8000-000000000001");
    private static final UUID BUZZ = UUID.fromString("f0000000-0000-7000-8000-000000000002");

    @Autowired
    ConversationRepository conversationRepository;

    @Autowired
    DirectMessageRepository directMessageRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    @DisplayName("누가 먼저 보내든 ID가 작은 회원이 앞에 저장된다")
    void saveLowerIdFirst() {
        Conversation conversation = conversationRepository.saveAndFlush(Conversation.create(BUZZ, WOODY));

        assertThat(conversation.getUserLow()).isEqualTo(WOODY);
        assertThat(conversation.getUserHigh()).isEqualTo(BUZZ);
    }

    @Test
    @DisplayName("같은 두 회원의 대화방을 또 만들면 DB가 막는다")
    void rejectSecondConversation() {
        conversationRepository.saveAndFlush(Conversation.create(WOODY, BUZZ));

        assertThatThrownBy(() -> conversationRepository.saveAndFlush(Conversation.create(BUZZ, WOODY)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("자기 자신과의 대화방은 만들 수 없다")
    void rejectSelfConversation() {
        assertThatThrownBy(() -> Conversation.create(WOODY, WOODY))
                .hasFieldOrPropertyWithValue("errorCode", ChatErrorCode.SELF_CONVERSATION);
    }

    @Test
    @DisplayName("쪽지는 저장한 순서대로 번호가 커지고, 읽음 위치는 대화방과 회원으로 찾는다")
    void saveMessagesAndRead() {
        UUID conversationId = conversationRepository
                .saveAndFlush(Conversation.create(WOODY, BUZZ))
                .getId();
        UUID firstId = saveMessage(conversationId, WOODY, "안녕");
        UUID secondId = saveMessage(conversationId, BUZZ, "반가워");
        entityManager.persist(ConversationRead.create(conversationId, BUZZ, firstId, Instant.now()));
        entityManager.flush();
        entityManager.clear();

        assertThat(findMessage(firstId).getSeq())
                .isLessThan(findMessage(secondId).getSeq());
        ConversationRead read =
                entityManager.find(ConversationRead.class, new ConversationRead.Key(conversationId, BUZZ));
        assertThat(read.getLastReadId()).isEqualTo(firstId);
    }

    private UUID saveMessage(UUID conversationId, UUID senderId, String body) {
        return directMessageRepository
                .saveAndFlush(DirectMessage.create(conversationId, senderId, body))
                .getId();
    }

    private DirectMessage findMessage(UUID id) {
        return directMessageRepository.findById(id).orElseThrow();
    }
}
