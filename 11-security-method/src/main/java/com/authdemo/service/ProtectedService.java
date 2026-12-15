package com.authdemo.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Map;

/** 被 @PreAuthorize + SpEL 保护的服务方法 */
@Service
public class ProtectedService {

    /** 仅系统管理员 */
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "spel", "hasRole('SYS_ADMIN')");
    }

    /** 审计或系统管理员 */
    @PreAuthorize("hasAnyRole('SYS_ADMIN','AUDIT_ADMIN')")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "spel", "hasAnyRole(...)");
    }

    /** SpEL 参数绑定：用户名必须等于当前登录名，或具备管理员角色 */
    @PreAuthorize("#username == authentication.name or hasRole('SYS_ADMIN')")
    public Map<String, Object> selfOrAdmin(String username) {
        return Map.of("success", true, "resource", "本人或管理员访问", "targetUser", username,
                "spel", "#username == authentication.name or hasRole('SYS_ADMIN')");
    }
}
