package com.sprint.mopl.global.migration;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
class FlywayMigrationTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("빈 DB에 초기 테이블 17개가 만들어진다")
    void createsAllTables() {
        List<String> tables = jdbcTemplate.queryForList(
                "select table_name from information_schema.tables where table_schema = database()", String.class);

        assertThat(tables)
                .contains(
                        "users",
                        "social_accounts",
                        "temporary_passwords",
                        "follows",
                        "contents",
                        "reviews",
                        "playlists",
                        "playlist_items",
                        "subscriptions",
                        "reactions",
                        "comments",
                        "watch_rooms",
                        "conversations",
                        "direct_messages",
                        "conversation_reads",
                        "notifications",
                        "notification_events");
    }

    @Test
    @DisplayName("업무 테이블에는 외래 키가 없다")
    void hasNoForeignKeys() {
        // Spring Batch가 직접 만드는 메타데이터 테이블은 제외한다.
        List<String> foreignKeys = jdbcTemplate.queryForList(
                "select constraint_name from information_schema.table_constraints"
                        + " where table_schema = database() and constraint_type = 'FOREIGN KEY'"
                        + " and lower(table_name) not like 'batch%'",
                String.class);

        assertThat(foreignKeys).isEmpty();
    }
}
