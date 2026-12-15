package com.authdemo.controller;

import com.authdemo.casbin.CasbinEnforcer;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CasbinController {

    private final CasbinEnforcer enforcer;
    public CasbinController(CasbinEnforcer enforcer) { this.enforcer = enforcer; }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        return Map.of("success", true, "username", username, "role", info[1], "roleName", DbUtil.roleName(info[1]));
    }

    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam String username, @RequestParam String resource,
                                     @RequestParam(defaultValue="read") String action) {
        boolean ok = enforcer.enforce(username, resource, action);
        return Map.of("success", ok, "granted", ok, "username", username,
                "resource", resource, "action", action, "method", "Casbin RBAC 策略引擎");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "Casbin 策略引擎（RBAC/ABAC）",
                "note", "model.conf 定义 matcher，policy 定义角色-资源-操作");
    }
}
