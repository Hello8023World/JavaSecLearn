package com.authdemo.policy;

import org.springframework.stereotype.Component;

/** 策略1：基于角色的 RBAC 策略（SpEL 表达式风格规则） */
@Component
public class RolePolicy implements AuthPolicy {
    @Override public String name() { return "RBAC 角色策略"; }
    @Override public boolean decide(AuthContext ctx) {
        // 表达式：system 资源仅 SYS_ADMIN 可写；audit 资源 SYS_ADMIN/AUDIT_ADMIN 可读
        return switch (ctx.getResource()) {
            case "system" -> "SYS_ADMIN".equals(ctx.getRole());
            case "audit" -> "SYS_ADMIN".equals(ctx.getRole()) || "AUDIT_ADMIN".equals(ctx.getRole());
            case "security" -> "SYS_ADMIN".equals(ctx.getRole()) || "SECURITY_ADMIN".equals(ctx.getRole());
            case "profile" -> true; // 任意登录用户
            default -> false;
        };
    }
}
