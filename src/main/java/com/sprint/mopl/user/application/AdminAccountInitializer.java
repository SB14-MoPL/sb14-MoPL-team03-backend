package com.sprint.mopl.user.application;

import com.sprint.mopl.user.domain.User;
import com.sprint.mopl.user.domain.UserRepository;
import com.sprint.mopl.user.domain.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableConfigurationProperties(AdminProperties.class)
@RequiredArgsConstructor
public class AdminAccountInitializer implements ApplicationRunner {

    private static final String ADMIN_NAME = "관리자";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(UserRole.ADMIN)) {
            return;
        }
        if (adminProperties.isEmpty()) {
            log.warn("관리자 계정 정보가 없어 만들지 않습니다.");
            return;
        }
        String passwordHash = passwordEncoder.encode(adminProperties.password());
        try {
            userRepository.saveAndFlush(User.createAdmin(adminProperties.email(), ADMIN_NAME, passwordHash));
            log.info("관리자 계정을 만들었습니다.");
        } catch (DataIntegrityViolationException e) {
            // 다른 서버가 먼저 만든 경우만 넘어감
            if (!userRepository.existsByRole(UserRole.ADMIN)) {
                throw e;
            }
            log.info("다른 서버가 관리자 계정을 먼저 만들었습니다.");
        }
    }
}
