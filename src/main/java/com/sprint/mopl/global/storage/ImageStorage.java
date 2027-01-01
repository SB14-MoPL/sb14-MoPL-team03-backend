package com.sprint.mopl.global.storage;

import org.springframework.web.multipart.MultipartFile;

/* 인터페이스로 두는 이유는 아직 S3 구성X, 요구사항에 맞춰 인터페이스를 두고 구현체로 로컬디스크, S3에 저장할수 있도록 구성 */
public interface ImageStorage {

    /* 이미지 저장하고 주소 반환 */
    String store(MultipartFile file, ImageFormat format);

    /* 기존 이미지 삭제 전용 메서드 */
    void delete(String imageUrl);
}
