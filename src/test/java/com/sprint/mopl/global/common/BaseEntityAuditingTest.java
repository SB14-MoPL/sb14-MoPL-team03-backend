package com.sprint.mopl.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.sprint.mopl.support.IntegrationTest;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class BaseEntityAuditingTest {

    @Entity(name = "immutable_sample")
    static class ImmutableSample extends BaseEntity {}

    @Entity(name = "updatable_sample")
    static class UpdatableSample extends BaseUpdatableEntity {

        private String name;

        void rename(String name) {
            this.name = name;
        }
    }

    @Entity(name = "soft_delete_sample")
    static class SoftDeleteSample extends BaseSoftDeleteEntity {}

    @Autowired
    EntityManager em;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("BaseEntity를 저장하면 식별자와 생성 시각이 자동으로 채워진다")
    void baseEntityOnPersist() {
        ImmutableSample sample = new ImmutableSample();

        em.persist(sample);
        em.flush();

        assertThat(sample.getId()).isNotNull();
        assertThat(sample.getCreatedAt()).isNotNull().isBeforeOrEqualTo(Instant.now());
    }

    @Test
    @DisplayName("식별자는 UUIDv7이고 먼저 만든 값이 더 작다")
    void idIsTimeOrderedUuidV7() {
        List<UUID> ids = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            ImmutableSample sample = new ImmutableSample();
            em.persist(sample);
            ids.add(sample.getId());
        }

        assertThat(ids).allSatisfy(id -> assertThat(id.version()).isEqualTo(7));
        // DB의 BINARY(16) 정렬과 같은 바이트 순서로 비교한다.
        assertThat(ids).isSortedAccordingTo(Comparator.comparing(UUID::toString));
    }

    @Test
    @DisplayName("BaseUpdatableEntity를 저장하면 생성·수정 시각이 함께 채워진다")
    void updatableEntityOnPersist() {
        UpdatableSample sample = new UpdatableSample();

        em.persist(sample);
        em.flush();

        assertThat(sample.getCreatedAt()).isNotNull();
        assertThat(sample.getUpdatedAt()).isEqualTo(sample.getCreatedAt());
    }

    @Test
    @DisplayName("BaseUpdatableEntity를 수정하면 수정 시각만 갱신된다")
    void updatableEntityOnUpdate() {
        UpdatableSample sample = new UpdatableSample();
        em.persist(sample);
        em.flush();
        Instant createdAt = sample.getCreatedAt();

        sample.rename("변경");
        em.flush();

        assertThat(sample.getCreatedAt()).isEqualTo(createdAt);
        assertThat(sample.getUpdatedAt()).isAfter(createdAt);
    }

    @Test
    @DisplayName("부모 클래스에 따라 필요한 공통 컬럼만 만들어진다")
    void commonColumns() {
        assertThat(columnTypes("immutable_sample"))
                .containsExactlyInAnyOrderEntriesOf(Map.of("id", "binary(16)", "created_at", "datetime(6)"));
        assertThat(columnTypes("updatable_sample"))
                .containsEntry("updated_at", "datetime(6)")
                .doesNotContainKey("deleted_at");
        assertThat(columnTypes("soft_delete_sample"))
                .containsEntry("updated_at", "datetime(6)")
                .containsEntry("deleted_at", "datetime(6)");
    }

    private Map<String, String> columnTypes(String table) {
        return jdbcTemplate
                .queryForList(
                        "select column_name as name, column_type as type from information_schema.columns"
                                + " where table_schema = database() and table_name = ?",
                        table)
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row.get("name"), row -> row.get("type").toString()));
    }
}
