package com.sprint.mopl.content.adapter.infra;

import com.sprint.mopl.content.domain.Content;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentRepository extends JpaRepository<Content, UUID>, ContentRepositoryCustom {
    Optional<Content> findByIdAndDeletedAtIsNull(UUID id);
}
