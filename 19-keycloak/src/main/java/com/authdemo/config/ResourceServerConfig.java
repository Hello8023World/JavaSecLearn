package com.authdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.stream.Collectors;

/** Keycloak 资源服务器：校验外部 IdP 签发的 JWT 的 realm role */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class ResourceServerConfig {

    public static final String SECRET = "keycloak-demo-realm-signing-key-external-idp-2026";

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(new javax.crypto.spec.SecretKeySpec(
                SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
    }

    /** 将 realm_access.roles 转成 ROLE_xxx 权限 */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            Object roles = jwt.getClaims().get("realm_access");
            Collection<org.springframework.security.core.GrantedAuthority> result = new java.util.ArrayList<>();
            if (roles instanceof java.util.Map) {
                Object r = ((java.util.Map<?, ?>) roles).get("roles");
                if (r instanceof java.util.List) {
                    for (Object role : (java.util.List<?>) r) {
                        result.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role));
                    }
                }
            }
            return result.stream().collect(Collectors.toList());
        });
        return conv;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtDecoder decoder, JwtAuthenticationConverter converter) throws Exception {
        http.csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/token", "/index.html").permitAll()
                .anyRequest().authenticated()
            .and()
            .oauth2ResourceServer(o -> o.jwt(j -> j.decoder(decoder).jwtAuthenticationConverter(converter)))
            .exceptionHandling().authenticationEntryPoint((req, resp, e) -> {
                resp.setStatus(401); resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"缺少 IdP Token(401)\"}");
            })
            .accessDeniedHandler((req, resp, e) -> {
                resp.setStatus(403); resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"IdP 角色不足(403)\"}");
            });
        return http.build();
    }
}
