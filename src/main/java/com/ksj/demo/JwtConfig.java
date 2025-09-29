package com.ksj.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;

@Configuration
public class JwtConfig {

    @Bean
    public JwtDecoder jwtDecoder() {
        // ✅ Keycloak Realm URL 로 변경
        return JwtDecoders.fromIssuerLocation("http://localhost:9091/realms/spring-test");
    }
}

