package com.sprint.mopl.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class OpenApiContractTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static JsonNode paths;

    @BeforeAll
    static void readOpenApiContract() throws IOException {
        paths = JSON.readTree(Files.readString(Path.of("docs/api/openapi.json")))
                .required("paths");
    }

    @Test
    @DisplayName("사용자 검색의 이메일 검색어는 선택 사항이며 최대 50자이다")
    void emailSearchHasMaximumLength() {
        JsonNode parameters = paths.required("/api/users").required("get").required("parameters");

        assertThat(parameters)
                .filteredOn(parameter -> parameter.path("name").asString().equals("emailLike"))
                .singleElement()
                .satisfies(parameter -> {
                    assertThat(parameter.required("in").asString()).isEqualTo("query");
                    assertThat(parameter.path("required").asBoolean()).isFalse();
                    JsonNode schema = parameter.required("schema");
                    assertThat(schema.required("type").asString()).isEqualTo("string");
                    JsonNode maximum = schema.required("maxLength");
                    assertThat(maximum.isIntegralNumber()).isTrue();
                    assertThat(maximum.longValue()).isEqualTo(50);
                });
    }

    @Test
    @DisplayName("최초 SSE 연결에 Last-Event-ID 헤더는 필요하지 않다")
    void firstSseConnectionDoesNotRequireLastEventId() {
        JsonNode parameters = paths.required("/api/sse").required("get").required("parameters");

        assertThat(parameters)
                .filteredOn(parameter -> parameter.path("name").asString().equalsIgnoreCase("Last-Event-ID"))
                .singleElement()
                .satisfies(parameter -> {
                    assertThat(parameter.required("in").asString()).isEqualTo("header");
                    assertThat(parameter.path("required").asBoolean()).isFalse();
                });
    }

    @Test
    @DisplayName("알림 SSE 예시의 ID는 중복 제거에 쓰이는 데이터의 eventId UUID와 같다")
    void notificationExampleUsesPayloadEventId() {
        String example = paths.at("/~1api~1sse/get/responses/200/content/text~1event-stream/example")
                .asString();

        assertThat(sseField(example, "event")).isEqualTo("notifications");

        String id = sseField(example, "id");
        JsonNode payload = JSON.readTree(sseField(example, "data"));
        assertThat(UUID.fromString(id).toString()).isEqualToIgnoringCase(id);
        assertThat(id).isEqualTo(payload.required("eventId").asString());
    }

    private static String sseField(String example, String name) {
        String prefix = name + ":";
        var fields = example.lines()
                .filter(line -> line.startsWith(prefix))
                .map(line -> line.substring(prefix.length()).stripLeading())
                .toList();
        assertThat(fields).as("SSE %s field", name).hasSize(1);
        return fields.getFirst();
    }
}
