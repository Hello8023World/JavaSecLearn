package com.authdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.stream.Collectors;

/** OAuth2 资源服务器：校验 JWT 中的 scope 声明 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class ResourceServerConfig {

    public static final String SECRET = "oauth2-demo-secret-key-for-jwt-scope-validation-2026";

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(
                new javax.crypto.spec.SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
    }

    /** 将 JWT 的 scope 声明转成 SCOPE_xxx 权限 */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            JwtGrantedAuthoritiesConverter delegate = new JwtGrantedAuthoritiesConverter();
            Collection<org.springframework.security.core.GrantedAuthority> scopes = delegate.convert(jwt);
            return scopes.stream().collect(Collectors.toList());
        });
        return conv;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtDecoder decoder,
                                           JwtAuthenticationConverter converter) throws Exception {
        http.csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/token", "/index.html").permitAll()
                .anyRequest().authenticated()
            .and()
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(decoder).jwtAuthenticationConverter(converter)))
            .exceptionHandling().authenticationEntryPoint((req, resp, e) -> {
                resp.setStatus(401); resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"缺少或无效 Bearer Token(401)\"}");
            })
            .accessDeniedHandler((req, resp, e) -> {
                resp.setStatus(403); resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"Scope 范围不足(403)\"}");
            });
        return http.build();
    }
}
