package com.blindbox.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 用于配置静态资源映射，使上传的文件可以通过URL直接访问
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** 从配置文件中读取文件上传路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 配置静态资源映射
     * 将 /files/** 的访问路径映射到本地文件上传目录，实现文件的在线访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + uploadPath);
    }
}
