package com.sprint.mopl.global.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sprint.mopl.global.exception.MoplException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

class ImageServiceTest {

    private static final int MAX_SIZE = 5 * 1024 * 1024;
    private static final byte[] JPEG = bytes("\u00FF\u00D8\u00FF\u00E0 body");
    private static final byte[] PNG = bytes("\u0089PNG\r\n\u001A\n body");
    private static final byte[] WEBP = bytes("RIFF\u0001\u0002\u0003\u0004WEBP body");

    private final ImageStorage imageStorage = mock(ImageStorage.class);
    private final ImageService imageService = new ImageService(imageStorage);

    static Stream<Arguments> supportedImages() {
        return Stream.of(
                Arguments.of(JPEG, ImageFormat.JPEG),
                Arguments.of(PNG, ImageFormat.PNG),
                Arguments.of(WEBP, ImageFormat.WEBP));
    }

    @ParameterizedTest
    @MethodSource("supportedImages")
    @DisplayName("JPG, PNG, WebP는 파일 내용으로 형식을 찾아 저장하고 주소를 반환한다")
    void uploadSupportedImage(byte[] content, ImageFormat format) {
        MockMultipartFile file = file("이름과-무관.txt", content);
        when(imageStorage.store(file, format)).thenReturn("/images/saved");

        assertThat(imageService.upload(file)).isEqualTo("/images/saved");
    }

    static Stream<byte[]> unsupportedContents() {
        return Stream.of(
                bytes("그냥 텍스트 파일"),
                bytes("GIF89a body"),
                bytes("RIFF\u0001\u0002\u0003\u0004WAVE body"),
                bytes("\u00FF"));
    }

    @ParameterizedTest
    @MethodSource("unsupportedContents")
    @DisplayName("확장자만 이미지로 바꾼 파일은 400으로 거절하고 저장하지 않는다")
    void rejectFakeImage(byte[] content) {
        assertRejected(file("fake.png", content), ImageErrorCode.UNSUPPORTED_IMAGE_FORMAT);
    }

    @Test
    @DisplayName("파일이 없거나 비어 있으면 400으로 거절한다")
    void rejectEmptyFile() {
        assertRejected(null, ImageErrorCode.EMPTY_IMAGE);
        assertRejected(file("empty.png", new byte[0]), ImageErrorCode.EMPTY_IMAGE);
    }

    @Test
    @DisplayName("정확히 5MB면 저장하고, 1바이트라도 넘으면 400으로 거절한다")
    void checkSizeLimit() {
        assertRejected(file("large.png", Arrays.copyOf(PNG, MAX_SIZE + 1)), ImageErrorCode.IMAGE_TOO_LARGE);

        imageService.upload(file("max.png", Arrays.copyOf(PNG, MAX_SIZE)));
        verify(imageStorage).store(any(), any());
    }

    private void assertRejected(MockMultipartFile file, ImageErrorCode errorCode) {
        assertThat(errorCode.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThatThrownBy(() -> imageService.upload(file))
                .isInstanceOfSatisfying(
                        MoplException.class, e -> assertThat(e.getErrorCode()).isEqualTo(errorCode));
        verifyNoInteractions(imageStorage);
    }

    private static MockMultipartFile file(String name, byte[] content) {
        return new MockMultipartFile("image", name, "image/png", content);
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.ISO_8859_1);
    }
}
