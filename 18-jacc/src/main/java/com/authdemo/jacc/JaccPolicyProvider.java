package com.authdemo.jacc;

import org.springframework.stereotype.Component;

import java.util.*;

/** 模拟 JACC Provider：容器在调用组件前询问此 Provider 是否授权 */
@Component
public class JaccPolicyProvider {

    /** 角色 -> 被授予的容器权限 */
    private final Map<String, List<JaccPermission>> rolePermissions = new HashMap<>();

    public JaccPolicyProvider() {
        for (String perm : List.of("system:write", "audit:read", "security:write", "profile:read"))
            rolePermissions.computeIfAbsent("SYS_ADMIN", k -> new ArrayList<>()).add(parse(perm));
        for (String perm : List.of("audit:read", "profile:read"))
            rolePermissions.computeIfAbsent("AUDIT_ADMIN", k -> new ArrayList<>()).add(parse(perm));
        for (String perm : List.of("security:write", "profile:read"))
            rolePermissions.computeIfAbsent("SECURITY_ADMIN", k -> new ArrayList<>()).add(parse(perm));
        rolePermissions.computeIfAbsent("NORMAL_USER", k -> new ArrayList<>()).add(parse("profile:read"));
    }

    private JaccPermission parse(String s) {
        String[] p = s.split(":");
        return new JaccPermission(p[0], p[1]);
    }

    /** JACC 核心决策：给定角色集合与目标权限，是否许可 */
    public boolean checkPermission(Set<String> roles, JaccPermission required) {
        for (String role : roles) {
            for (JaccPermission granted : rolePermissions.getOrDefault(role, List.of())) {
                if (granted.implies(required)) return true;
            }
        }
        return false;
    }
}
