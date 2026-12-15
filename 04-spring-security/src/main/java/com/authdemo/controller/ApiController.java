package com.authdemo.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        String user = SecurityContextHolder.getContext().getAuthentication().getName();
        return Map.of("success", true, "username", user, "resource", "个人中心",
                "method", "Spring Security 框架");
    }

    @GetMapping("/system")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "method", "Spring Security 框架（hasRole ADMIN）");
    }

    @GetMapping("/audit")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "method", "Spring Security 框架（hasAnyRole）");
    }
}
