package com.sprint.mopl.user.application;

import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.user.application.command.CreateUserCommand;
import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserErrorCode;
import com.sprint.mopl.user.domain.UserRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCommandService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User create(CreateUserCommand command) {
        String email = User.normalizeEmail(command.email());
        if (userRepository.existsByEmail(email)) {
            throw new MoplException(UserErrorCode.EMAIL_DUPLICATED);
        }
        String passwordHash = passwordEncoder.encode(command.password());
        User user = User.create(email, command.name(), passwordHash);
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // 동시에 가입해서 중복된 경우
            throw new MoplException(UserErrorCode.EMAIL_DUPLICATED, Map.of(), e);
        }
    }
}
