package com.authdemo.controller;

import com.authdemo.util.DbUtil;
import com.authdemo.util.TokenService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final TokenService tokenService;
    public ApiController(TokenService tokenService) { this.tokenService = tokenService; }

    /** 模拟授权服务器：登录签发带 scope 的 access_token */
    @PostMapping("/token")
    public Map<String, Object> token(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        String token = tokenService.issue(username, info[1]);
        return Map.of("success", true, "username", username, "role", info[1],
                "roleName", DbUtil.roleName(info[1]), "access_token", token, "token_type", "Bearer");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "OAuth2 Resource Server + JWT Scope",
                "note", "请求需带 Authorization: Bearer <access_token>");
    }

    /** Scope 校验：需要 system:write 范围 */
    @PreAuthorize("hasAuthority('SCOPE_system:write')")
    @GetMapping("/system")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "requiredScope", "system:write",
                "method", "OAuth2 Scope 校验");
    }

    /** Scope 校验：需要 audit:read 范围 */
    @PreAuthorize("hasAuthority('SCOPE_audit:read')")
    @GetMapping("/audit")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "requiredScope", "audit:read",
                "method", "OAuth2 Scope 校验");
    }
}
