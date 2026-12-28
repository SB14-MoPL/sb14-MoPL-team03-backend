package com.sprint.mopl.global.config;

import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * 프론트엔드 SPA 화면 주소를 {@code static/index.html}로 연결한다.
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    private static final List<String> EXCLUDED_PREFIXES = List.of("api", "ws", "actuator", "swagger-ui", "v3/api-docs");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (isExcludedPath(resourcePath) || hasFileExtension(resourcePath)) {
                            return null;
                        }
                        return new ClassPathResource("/static/index.html");
                    }
                });
    }

    private boolean isExcludedPath(String resourcePath) {
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        return EXCLUDED_PREFIXES.stream()
                .anyMatch(prefix -> normalized.equals(prefix) || normalized.startsWith(prefix + "/"));
    }

    private boolean hasFileExtension(String resourcePath) {
        int lastSlash = resourcePath.lastIndexOf('/');
        String lastSegment = lastSlash >= 0 ? resourcePath.substring(lastSlash + 1) : resourcePath;
        return lastSegment.contains(".");
    }
}
