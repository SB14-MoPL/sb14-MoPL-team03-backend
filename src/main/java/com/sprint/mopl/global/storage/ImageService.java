package com.sprint.mopl.global.storage;

import static com.sprint.mopl.global.storage.ImageErrorCode.EMPTY_IMAGE;
import static com.sprint.mopl.global.storage.ImageErrorCode.IMAGE_TOO_LARGE;
import static com.sprint.mopl.global.storage.ImageErrorCode.UNSUPPORTED_IMAGE_FORMAT;

import com.sprint.mopl.global.exception.MoplException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ImageService {

    private static final long MAX_SIZE = 5 * 1024 * 1024;

    private final ImageStorage imageStorage;

    /* 이미지를 검사해 저장하고 화면에서 열 수 있는 주소를 반환한다. */
    public String upload(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new MoplException(EMPTY_IMAGE);
        }
        if (multipartFile.getSize() > MAX_SIZE) {
            throw new MoplException(IMAGE_TOO_LARGE);
        }
        return imageStorage.store(multipartFile, detectFormat(multipartFile));
    }

    /* 확장자 확인 및 보존 */
    private ImageFormat detectFormat(MultipartFile multipartFile) {
        String header = readHeader(multipartFile);
        /* */
        if (header.startsWith("\u00FF\u00D8\u00FF")) {
            return ImageFormat.JPEG;
        }
        if (header.startsWith("\u0089PNG\r\n\u001A\n")) {
            return ImageFormat.PNG;
        }
        if (header.startsWith("RIFF") && header.startsWith("WEBP", 8)) {
            return ImageFormat.WEBP;
        }
        throw new MoplException(UNSUPPORTED_IMAGE_FORMAT);
    }

    /* 앞에 헤더 읽는 메서드 */
    private String readHeader(MultipartFile multipartFile) {
        try (InputStream input = multipartFile.getInputStream()) {
            return new String(input.readNBytes(12), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
