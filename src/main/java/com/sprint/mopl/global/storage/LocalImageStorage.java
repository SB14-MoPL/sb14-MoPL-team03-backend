package com.sprint.mopl.global.storage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@Profile("!prod")
public class LocalImageStorage implements ImageStorage {

    private static final String URL_PREFIX = "/images/";

    private final Path root;

    public LocalImageStorage(@Value("${mopl.image.local-disk}") String localDisk) {
        this.root = Path.of(localDisk).toAbsolutePath().normalize();
    }

    @Override
    public String store(MultipartFile file, ImageFormat format) {
        String fileName = UUID.randomUUID() + "." + format.getExtension();
        try (InputStream input = file.getInputStream()) {
            Files.createDirectories(root);
            Files.copy(input, root.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return URL_PREFIX + fileName;
    }

    @Override
    public void delete(String imageUrl) {
        /* 실제 디스크에 저장된 이미지만 */
        if (imageUrl == null || !imageUrl.startsWith(URL_PREFIX)) {
            return;
        }
        /* 어플리케이션 설정한 경로에 있는 이미지만 */
        Path target = root.resolve(imageUrl.substring(URL_PREFIX.length())).normalize();
        if (!root.equals(target.getParent())) {
            return;
        }
        /* 이미지 물리삭제 */
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
