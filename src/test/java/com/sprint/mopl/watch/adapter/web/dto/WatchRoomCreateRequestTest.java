package com.sprint.mopl.watch.adapter.web.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.watch.application.command.CreateWatchRoomCommand;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class WatchRoomCreateRequestTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final UUID CONTENT_ID = UUID.randomUUID();
    private static final UUID CONNECTION_ID = UUID.randomUUID();

    private final Validator validator = FACTORY.getValidator();

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"토이 스토리 같이 봐요", " 앞뒤 공백 ", "a"})
    @DisplayName("제목은 생략하거나 쓸 수 있다")
    void acceptsTitle(String title) {
        assertThat(invalidFields(new WatchRoomCreateRequest(CONTENT_ID, title, CONNECTION_ID)))
                .isEmpty();
    }

    @Test
    @DisplayName("제목은 100자까지 되고 101자는 안 된다")
    void limitsTitleLength() {
        assertThat(invalidFields(new WatchRoomCreateRequest(CONTENT_ID, "가".repeat(100), CONNECTION_ID)))
                .isEmpty();
        assertThat(invalidFields(new WatchRoomCreateRequest(CONTENT_ID, "가".repeat(101), CONNECTION_ID)))
                .containsExactly("title");
    }

    @Test
    @DisplayName("이모지도 한 글자로 센다")
    void countsEmojiAsOneCharacter() {
        assertThat(invalidFields(new WatchRoomCreateRequest(CONTENT_ID, "🍿".repeat(100), CONNECTION_ID)))
                .isEmpty();
        assertThat(invalidFields(new WatchRoomCreateRequest(CONTENT_ID, "🍿".repeat(101), CONNECTION_ID)))
                .containsExactly("title");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\n"})
    @DisplayName("빈 제목이나 공백뿐인 제목은 안 된다")
    void rejectsBlankTitle(String title) {
        assertThat(invalidFields(new WatchRoomCreateRequest(CONTENT_ID, title, CONNECTION_ID)))
                .containsExactly("title");
    }

    @Test
    @DisplayName("작품과 연결 ID는 꼭 있어야 한다")
    void requiresContentAndConnection() {
        assertThat(invalidFields(new WatchRoomCreateRequest(null, null, null)))
                .containsExactlyInAnyOrder("contentId", "connectionId");
    }

    @Test
    @DisplayName("방장 ID를 더해 커맨드로 바꾼다")
    void convertsToCommand() {
        UUID hostId = UUID.randomUUID();

        CreateWatchRoomCommand command = new WatchRoomCreateRequest(CONTENT_ID, "제목", CONNECTION_ID).toCommand(hostId);

        assertThat(command).isEqualTo(new CreateWatchRoomCommand(hostId, CONTENT_ID, "제목", CONNECTION_ID));
    }

    private List<String> invalidFields(WatchRoomCreateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .toList();
    }
}
