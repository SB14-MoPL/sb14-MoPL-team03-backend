package com.sprint.mopl.global.config;

import com.sprint.mopl.global.web.LoginUserIdResolver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 컨트롤러에서 {@code @LoginUserId}를 쓸 수 있게 등록한다. */
@Configuration
@RequiredArgsConstructor
public class LoginUserWebConfig implements WebMvcConfigurer {

    private final LoginUserIdResolver loginUserIdResolver;

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(loginUserIdResolver);
    }
}
