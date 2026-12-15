package com.authdemo.config;

import com.authdemo.acl.DocumentPermissionEvaluator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/login", "/index.html").permitAll()
                .anyRequest().authenticated()
            .and()
            .formLogin().loginProcessingUrl("/api/login")
                .successHandler((req, resp, auth) -> {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":true,\"username\":\"" + auth.getName() + "\"}");
                })
                .failureHandler((req, resp, e) -> {
                    resp.setStatus(401); resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":false,\"error\":\"账号或密码错误\"}");
                }).permitAll()
            .and().logout().logoutUrl("/api/logout").permitAll()
            .and().exceptionHandling().authenticationEntryPoint((req, resp, e) -> {
                resp.setStatus(401); resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"未登录(401)\"}");
            })
            .accessDeniedHandler((req, resp, e) -> {
                resp.setStatus(403); resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"ACL 域对象权限不足(403)\"}");
            });
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        InMemoryUserDetailsManager mgr = new InMemoryUserDetailsManager();
        mgr.createUser(User.withUsername("admin").password("123456").roles("SYS_ADMIN").build());
        mgr.createUser(User.withUsername("auditor").password("123456").roles("AUDIT_ADMIN").build());
        mgr.createUser(User.withUsername("security").password("123456").roles("SECURITY_ADMIN").build());
        mgr.createUser(User.withUsername("user").password("123456").roles("NORMAL_USER").build());
        return mgr;
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return NoOpPasswordEncoder.getInstance(); }

    /** 注入自定义 PermissionEvaluator，供 @PreAuthorize("hasPermission(...)") 使用 */
    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler(DocumentPermissionEvaluator evaluator) {
        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
        handler.setPermissionEvaluator(evaluator);
        return handler;
    }
}
