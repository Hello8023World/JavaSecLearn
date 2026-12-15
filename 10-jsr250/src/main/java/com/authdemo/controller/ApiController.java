package com.authdemo.controller;

import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @PermitAll
    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "JSR-250 @PermitAll");
    }

    @RolesAllowed("SYS_ADMIN")
    @GetMapping("/system")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "method", "JSR-250 @RolesAllowed(SYS_ADMIN)");
    }

    @RolesAllowed({"SYS_ADMIN", "AUDIT_ADMIN"})
    @GetMapping("/audit")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "method", "JSR-250 @RolesAllowed");
    }
}
