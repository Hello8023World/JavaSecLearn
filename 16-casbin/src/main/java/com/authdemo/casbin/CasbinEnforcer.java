package com.authdemo.casbin;

import org.casbin.jcasbin.main.Enforcer;
import org.casbin.jcasbin.model.Model;
import org.springframework.stereotype.Component;

/** Casbin 执行器：内联 model（避免 jar 内文件路径问题）+ 内存 policy（RBAC） */
@Component
public class CasbinEnforcer {
    private final Enforcer enforcer;

    private static final String MODEL = """
        [request_definition]
        r = sub, obj, act

        [policy_definition]
        p = sub, obj, act

        [role_definition]
        g = _, _

        [policy_effect]
        e = some(where (p_eft == allow))

        [matchers]
        m = g(r.sub, p.sub) && r.obj == p.obj && r.act == p.act
        """;

    public CasbinEnforcer() {
        Model model = new Model();
        model.loadModelFromText(MODEL);
        enforcer = new Enforcer(model);
        enforcer.addGroupingPolicy("admin", "SYS_ADMIN");
        enforcer.addGroupingPolicy("auditor", "AUDIT_ADMIN");
        enforcer.addGroupingPolicy("security", "SECURITY_ADMIN");
        enforcer.addGroupingPolicy("user", "NORMAL_USER");
        enforcer.addPolicy("SYS_ADMIN", "system", "write");
        enforcer.addPolicy("SYS_ADMIN", "audit", "read");
        enforcer.addPolicy("SYS_ADMIN", "security", "write");
        enforcer.addPolicy("SYS_ADMIN", "profile", "read");
        enforcer.addPolicy("AUDIT_ADMIN", "audit", "read");
        enforcer.addPolicy("AUDIT_ADMIN", "profile", "read");
        enforcer.addPolicy("SECURITY_ADMIN", "security", "write");
        enforcer.addPolicy("SECURITY_ADMIN", "profile", "read");
        enforcer.addPolicy("NORMAL_USER", "profile", "read");
    }

    public boolean enforce(String username, String resource, String action) {
        return enforcer.enforce(username, resource, action);
    }
}
