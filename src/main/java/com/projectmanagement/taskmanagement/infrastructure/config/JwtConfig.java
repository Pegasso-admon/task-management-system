package com.projectmanagement.taskmanagement.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtConfig {

    private String secret = "your-secret-key-here-change-this-in-production";
    private long expiration = 86400000; // 24 hours in milliseconds
    private String tokenPrefix = "Bearer ";
    private String headerString = "Authorization";
}
