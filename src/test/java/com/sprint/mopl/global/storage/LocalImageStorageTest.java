package com.sprint.mopl.global.storage;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;

class LocalImageStorageTest {

    private static final byte[] CONTENT = {1, 2, 3};

    @TempDir
    Path tempDir;

    private Path root;
    private LocalImageStorage storage;

    @BeforeEach
    void setUp() {
        root = tempDir.resolve("uploads");
        storage = new LocalImageStorage(root.toString());
    }

    @Test
    @DisplayName("원래 이름에 ../가 있어도 정한 폴더 안에 새 이름으로 저장한다")
    void storeInsideRoot() throws IOException {
        String url = store("../../evil.png");

        assertThat(url).matches("/images/[0-9a-f-]{36}\\.png");
        assertThat(root.resolve(fileName(url))).hasBinaryContent(CONTENT);
        try (var files = Files.list(tempDir)) {
            assertThat(files).containsExactly(root);
        }
    }

    @Test
    @DisplayName("저장한 이미지를 지우고, 이미 없는 이미지는 그냥 넘어간다")
    void deleteStoredImage() {
        String url = store("a.png");

        storage.delete(url);
        storage.delete(url);

        assertThat(root.resolve(fileName(url))).doesNotExist();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(
            strings = {
                "https://image.tmdb.org/t/p/w500/a.png",
                DefaultImage.THUMBNAIL_URL,
                "/images/",
                "/images/../outside.png",
                "/images/sub/../../outside.png"
            })
    @DisplayName("외부 주소, 기본 이미지, 저장 폴더 밖을 가리키는 주소로는 아무것도 지우지 않는다")
    void ignoreOtherUrls(String url) throws IOException {
        String stored = store("a.png");
        Path outside = Files.write(tempDir.resolve("outside.png"), CONTENT);

        storage.delete(url);

        assertThat(outside).exists();
        assertThat(root.resolve(fileName(stored))).exists();
    }

    private String store(String originalName) {
        return storage.store(new MockMultipartFile("image", originalName, "image/png", CONTENT), ImageFormat.PNG);
    }

    private String fileName(String url) {
        return url.substring("/images/".length());
    }
}
