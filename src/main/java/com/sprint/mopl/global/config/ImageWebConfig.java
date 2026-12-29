package com.sprint.mopl.global.config;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/* 로컬 디스크에서 이미지가 저장된 경로로 들어가 이미지 띄움(로컬용)
 * 운영은 추후 S3에 이미지 업로드 예정 */
@Configuration
@Profile("!prod")
public class ImageWebConfig implements WebMvcConfigurer {

    private final String location;

    public ImageWebConfig(@Value("${mopl.image.local-disk}") String localDisk) {
        String uri = Path.of(localDisk).toAbsolutePath().normalize().toUri().toString();
        // 폴더가 아직 없으면 toUri()가 끝에 /를 붙이지 않는다
        this.location = uri.endsWith("/") ? uri : uri + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**").addResourceLocations(location);
    }
}
