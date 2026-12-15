package com.authdemo.controller;

import com.authdemo.jacc.JaccPermission;
import com.authdemo.jacc.JaccPolicyProvider;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class JaccController {

    private final JaccPolicyProvider provider;
    public JaccController(JaccPolicyProvider provider) { this.provider = provider; }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        return Map.of("success", true, "username", username, "role", info[1], "roleName", DbUtil.roleName(info[1]));
    }

    /** 模拟容器调用组件前的 JACC 授权决策 */
    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam String username, @RequestParam String password,
                                     @RequestParam String resource, @RequestParam String action) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "认证失败");
        JaccPermission required = new JaccPermission(resource, action);
        boolean ok = provider.checkPermission(Set.of(info[1]), required);
        return Map.of("success", ok, "granted", ok, "role", info[1],
                "required", resource + ":" + action, "method", "JACC Provider checkPermission");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "JACC 容器鉴权契约",
                "note", "容器调用组件前询问 JACC Provider 进行授权决策");
    }
}
