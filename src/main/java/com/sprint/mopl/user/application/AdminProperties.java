package com.sprint.mopl.user.application;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "mopl.admin")
public record AdminProperties(String email, String password) {

    public boolean isEmpty() {
        return !StringUtils.hasText(email) || !StringUtils.hasText(password);
    }

    // 로그에 비밀번호 안 찍히게
    @Override
    public String toString() {
        return "AdminProperties[password=숨김]";
    }
}
