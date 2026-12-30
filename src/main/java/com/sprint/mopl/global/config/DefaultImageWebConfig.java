package com.sprint.mopl.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/* 기본 이미지를 {@code /defaults/**} 주소로 연다. {@code static/}은 프론트엔드 빌드로 통째로 교체되므로 따로 둔다. */
@Configuration
public class DefaultImageWebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/defaults/**").addResourceLocations("classpath:/defaults/");
    }
}
