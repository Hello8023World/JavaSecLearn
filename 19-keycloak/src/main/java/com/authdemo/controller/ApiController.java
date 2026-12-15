package com.authdemo.controller;

import com.authdemo.util.DbUtil;
import com.authdemo.util.IdpTokenService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final IdpTokenService idp;
    public ApiController(IdpTokenService idp) { this.idp = idp; }

    /** 模拟外部 IdP 登录签发 token */
    @PostMapping("/token")
    public Map<String, Object> token(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        return Map.of("success", true, "username", username, "role", info[1],
                "roleName", DbUtil.roleName(info[1]), "access_token", idp.issue(username, info[1]),
                "issuer", "http://localhost:8080/realms/auth-demo");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "Keycloak 外部 IdP 鉴权（资源服务器）",
                "note", "Bearer Token 来自外部 IdP，携带 realm_access.roles");
    }

    @PreAuthorize("hasRole('SYS_ADMIN')")
    @GetMapping("/system")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "method", "IdP realm role: SYS_ADMIN");
    }

    @PreAuthorize("hasAnyRole('SYS_ADMIN','AUDIT_ADMIN')")
    @GetMapping("/audit")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "method", "IdP realm role");
    }
}
