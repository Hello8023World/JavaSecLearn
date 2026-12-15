package com.authdemo.policy;

import org.springframework.stereotype.Component;

/** 策略2：所有者策略 —— 资源所有者可写，其他人只能读 */
@Component
public class OwnerPolicy implements AuthPolicy {
    @Override public String name() { return "Owner 所有者策略"; }
    @Override public boolean decide(AuthContext ctx) {
        if ("read".equalsIgnoreCase(ctx.getAction())) return true;
        return ctx.getUsername().equals("admin") || "SYS_ADMIN".equals(ctx.getRole());
    }
}
