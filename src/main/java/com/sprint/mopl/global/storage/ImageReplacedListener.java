package com.sprint.mopl.global.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** 이미지가 바뀌면 커밋이 끝난 뒤 이전 파일을 지운다. */
@Component
@RequiredArgsConstructor
public class ImageReplacedListener {

    private final ImageStorage imageStorage;

    @TransactionalEventListener
    public void deleteOldImage(ImageReplacedEvent event) {
        imageStorage.delete(event.oldImageUrl());
    }
}
