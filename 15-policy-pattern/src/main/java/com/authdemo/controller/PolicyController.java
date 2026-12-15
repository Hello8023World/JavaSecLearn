package com.authdemo.controller;

import com.authdemo.policy.*;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PolicyController {

    private final PolicyEngine engine;
    public PolicyController(PolicyEngine engine) { this.engine = engine; }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        return Map.of("success", true, "username", username, "role", info[1], "roleName", DbUtil.roleName(info[1]));
    }

    @GetMapping("/decide")
    public Map<String, Object> decide(@RequestParam String username, @RequestParam String password,
                                      @RequestParam String resource, @RequestParam(defaultValue="read") String action) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "认证失败");
        AuthContext ctx = new AuthContext(username, info[1], resource, action);
        PolicyEngine.Decision d = engine.evaluate(ctx);
        return Map.of("success", d.granted(), "granted", d.granted(), "matchedPolicy", d.matchedPolicy(),
                "resource", resource, "action", action, "method", "策略模式 + RBAC/Owner 策略引擎");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "自定义策略模式 / 表达式鉴权",
                "policies", engine == null ? "" : "RBAC + Owner 策略组合");
    }
}
