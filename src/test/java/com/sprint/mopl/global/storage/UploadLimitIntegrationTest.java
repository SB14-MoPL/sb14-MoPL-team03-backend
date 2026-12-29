package com.sprint.mopl.global.storage;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.TestcontainersConfig;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// MockMvc에는 업로드 한도가 적용되지 않아 실제 서버를 띄운다
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class UploadLimitIntegrationTest {

    private static final String TOKEN = "test-token";

    @Value("${local.server.port}")
    int port;

    @Test
    @DisplayName("서버 업로드 한도(10MB)를 넘으면 연결을 끊지 않고 400과 공통 에러 응답을 준다")
    void overLimitReturns400() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/users"))
                    .header("Content-Type", "multipart/form-data; boundary=boundary")
                    .header("Cookie", "XSRF-TOKEN=" + TOKEN)
                    .header("X-XSRF-TOKEN", TOKEN)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody(14 * 1024 * 1024)))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(response.body()).contains(ImageErrorCode.IMAGE_TOO_LARGE.getMessage());
        }
    }

    private byte[] multipartBody(int fileSize) {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.writeBytes(("--boundary\r\n"
                        + "Content-Disposition: form-data; name=\"image\"; filename=\"a.png\"\r\n"
                        + "Content-Type: image/png\r\n\r\n")
                .getBytes(StandardCharsets.UTF_8));
        body.writeBytes(new byte[fileSize]);
        body.writeBytes("\r\n--boundary--\r\n".getBytes(StandardCharsets.UTF_8));
        return body.toByteArray();
    }
}
