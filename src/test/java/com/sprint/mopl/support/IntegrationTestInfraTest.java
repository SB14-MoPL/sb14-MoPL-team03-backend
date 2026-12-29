package com.sprint.mopl.support;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
class IntegrationTestInfraTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    RedisConnectionFactory redisConnectionFactory;

    @Test
    @DisplayName("MySQL 컨테이너에 연결된다")
    void mysqlConnected() {
        String version = jdbcTemplate.queryForObject("select version()", String.class);

        assertThat(version).startsWith("8.4");
    }

    @Test
    @DisplayName("Redis 컨테이너에 연결된다")
    void redisConnected() {
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            String version = connection.serverCommands().info("server").getProperty("redis_version");

            assertThat(version).startsWith("7.2");
        }
    }
}
