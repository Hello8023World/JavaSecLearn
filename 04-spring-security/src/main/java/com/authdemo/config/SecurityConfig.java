package com.authdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/** Spring Security 配置：内存用户（演示），按角色授权 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/login", "/", "/index.html", "/css/**").permitAll()
                .antMatchers("/api/system").hasRole("ADMIN")
                .antMatchers("/api/audit").hasAnyRole("ADMIN", "AUDIT")
                .antMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
            .and()
            .formLogin()
                .loginProcessingUrl("/api/login")
                .successHandler((req, resp, auth) -> {
                    resp.setContentType("application/json;charset=UTF-8");
                    String role = auth.getAuthorities().stream()
                        .map(a -> a.getAuthority()).filter(a -> a.startsWith("ROLE_")).findFirst().orElse("");
                    resp.getWriter().write(String.format(
                        "{\"success\":true,\"username\":\"%s\",\"role\":\"%s\",\"roleName\":\"%s\"}",
                        auth.getName(), role, roleName(role)));
                })
                .failureHandler((req, resp, e) -> {
                    resp.setStatus(401);
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":false,\"error\":\"账号或密码错误\"}");
                })
                .permitAll()
            .and()
            .logout().logoutUrl("/api/logout")
                .logoutSuccessHandler((req, resp, auth) -> {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":true,\"msg\":\"已退出\"}");
                }).permitAll()
            .and()
            .exceptionHandling().authenticationEntryPoint((req, resp, e) -> {
                resp.setStatus(401);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"未登录(401)\"}");
            });
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        InMemoryUserDetailsManager mgr = new InMemoryUserDetailsManager();
        mgr.createUser(User.withUsername("admin").password("123456").roles("ADMIN", "AUDIT", "SECURITY").build());
        mgr.createUser(User.withUsername("auditor").password("123456").roles("AUDIT").build());
        mgr.createUser(User.withUsername("security").password("123456").roles("SECURITY").build());
        mgr.createUser(User.withUsername("user").password("123456").roles("USER").build());
        return mgr;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // 演示用明文
    }

    private String roleName(String role) {
        return switch (role) {
            case "ROLE_ADMIN" -> "系统管理员";
            case "ROLE_AUDIT" -> "审计管理员";
            case "ROLE_SECURITY" -> "安全管理员";
            default -> "普通用户";
        };
    }
}
