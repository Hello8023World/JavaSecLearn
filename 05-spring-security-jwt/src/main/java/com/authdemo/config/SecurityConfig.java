package com.authdemo.config;

import com.authdemo.filter.JwtFilter;
import com.authdemo.util.DbUtil;
import com.authdemo.util.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** JWT 无状态鉴权 Security 配置 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final JwtUtil jwtUtil;

    public SecurityConfig(JwtFilter jwtFilter, JwtUtil jwtUtil) {
        this.jwtFilter = jwtFilter;
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/api/auth/login").permitAll()
                .antMatchers("/", "/index.html").permitAll()
                .antMatchers("/api/system").hasRole("SYS_ADMIN")
                .antMatchers("/api/audit").hasAnyRole("SYS_ADMIN", "AUDIT_ADMIN")
                .anyRequest().authenticated()
            .and()
            .exceptionHandling().authenticationEntryPoint((req, resp, e) -> {
                resp.setStatus(401);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"未登录或Token无效(401)\"}");
            })
            .accessDeniedHandler((req, resp, e) -> {
                resp.setStatus(403);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"权限不足(403)\"}");
            });
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    /** 登录接口：校验账号密码后签发 JWT */
    @RestController
    public static class LoginController {
        private final JwtUtil jwtUtil;
        public LoginController(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

        @PostMapping("/api/auth/login")
        public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
            String[] info = DbUtil.login(username, password);
            if (info == null) return Map.of("success", false, "error", "账号或密码错误");
            String token = jwtUtil.generate(username, info[1]);
            return Map.of("success", true, "username", username, "realName", info[0],
                    "role", info[1], "roleName", DbUtil.roleName(info[1]), "token", token);
        }

        @GetMapping("/api/profile")
        public Map<String, Object> profile(@RequestAttribute(name = "x-username", required = false) String x) {
            org.springframework.security.core.Authentication auth =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            return Map.of("success", true, "username", auth.getName(),
                    "method", "Spring Security + JWT 无状态鉴权");
        }

        @GetMapping("/api/system")
        public Map<String, Object> system() {
            return Map.of("success", true, "resource", "系统管理", "method", "JWT 角色校验 SYS_ADMIN");
        }

        @GetMapping("/api/audit")
        public Map<String, Object> audit() {
            return Map.of("success", true, "resource", "审计查看", "method", "JWT 角色校验 AUDIT_ADMIN");
        }
    }
}
