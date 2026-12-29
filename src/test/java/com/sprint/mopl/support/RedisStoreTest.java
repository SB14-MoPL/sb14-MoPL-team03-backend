package com.sprint.mopl.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

@IntegrationTest
class RedisStoreTest {

    private static final String KEY = "test:redis-store";

    @Autowired
    StringRedisTemplate redisTemplate;

    @AfterEach
    void cleanUp() {
        redisTemplate.delete(KEY);
    }

    @Test
    @DisplayName("저장한 값을 읽을 수 있다")
    void savesAndReads() {
        redisTemplate.opsForValue().set(KEY, "hello");

        String value = redisTemplate.opsForValue().get(KEY);

        assertThat(value).isEqualTo("hello");
    }

    @Test
    @DisplayName("만료 시간이 지나면 값이 사라진다")
    void expires() {
        redisTemplate.opsForValue().set(KEY, "hello", Duration.ofSeconds(1));

        assertThat(redisTemplate.opsForValue().get(KEY)).isEqualTo("hello");
        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(
                        () -> assertThat(redisTemplate.opsForValue().get(KEY)).isNull());
    }
}
