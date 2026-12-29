package com.sprint.mopl.user.application;

import com.sprint.mopl.user.api.port.UserQueryPort;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserQueryService implements UserQueryPort {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID userId) {
        return userRepository.existsById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLocked(UUID userId) {
        return userRepository.existsByIdAndLockedTrue(userId);
    }
}
