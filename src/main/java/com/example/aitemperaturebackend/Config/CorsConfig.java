package com.example.aitemperaturebackend.Config; // 确保包名与你的项目结构一致

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 1. 对所有API路径生效
                .allowedOrigins("http://localhost:5173") // 2. 允许这个源的请求
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 3. 允许的HTTP方法
                .allowCredentials(true) // 4. 是否允许发送Cookie
                .maxAge(3600); // 5. 预检请求的有效期，单位秒
    }
}