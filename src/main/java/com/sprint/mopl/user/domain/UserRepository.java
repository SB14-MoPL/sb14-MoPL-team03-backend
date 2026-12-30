package com.sprint.mopl.user.domain;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    boolean existsByRole(UserRole role);

    boolean existsByIdAndLockedTrue(UUID id);
}
