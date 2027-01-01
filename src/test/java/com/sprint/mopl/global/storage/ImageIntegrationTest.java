package com.sprint.mopl.global.storage;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mopl.support.IntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

// 커밋 뒤의 동작을 확인하므로 @Transactional을 붙이지 않는다
@IntegrationTest
@AutoConfigureMockMvc
class ImageIntegrationTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3, 4};

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ImageService imageService;

    @Autowired
    ImageStorage imageStorage;

    @Autowired
    ApplicationEventPublisher eventPublisher;

    @Autowired
    TransactionTemplate transactionTemplate;

    private String imageUrl;

    @BeforeEach
    void upload() {
        imageUrl = imageService.upload(new MockMultipartFile("image", "a.png", "image/png", PNG));
    }

    @AfterEach
    void cleanUp() {
        imageStorage.delete(imageUrl);
    }

    @Test
    @DisplayName("저장한 이미지를 돌려받은 주소로 열 수 있다")
    void openStoredImage() throws Exception {
        mockMvc.perform(get(imageUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(PNG));
    }

    @Test
    @DisplayName("없는 이미지 주소는 404를 반환한다")
    void missingImageReturns404() throws Exception {
        mockMvc.perform(get("/images/none.png")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("기본 썸네일을 주소로 열 수 있다")
    void openDefaultThumbnail() throws Exception {
        mockMvc.perform(get(DefaultImage.THUMBNAIL_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/svg+xml"));
    }

    @Test
    @DisplayName("이미지를 바꾼 트랜잭션이 커밋되면 이전 파일을 지운다")
    void deleteOldImageAfterCommit() throws Exception {
        transactionTemplate.executeWithoutResult(
                status -> eventPublisher.publishEvent(new ImageReplacedEvent(imageUrl)));

        mockMvc.perform(get(imageUrl)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("이미지를 바꾼 트랜잭션이 롤백되면 이전 파일을 그대로 둔다")
    void keepOldImageAfterRollback() throws Exception {
        transactionTemplate.executeWithoutResult(status -> {
            eventPublisher.publishEvent(new ImageReplacedEvent(imageUrl));
            status.setRollbackOnly();
        });

        mockMvc.perform(get(imageUrl)).andExpect(status().isOk());
    }
}
