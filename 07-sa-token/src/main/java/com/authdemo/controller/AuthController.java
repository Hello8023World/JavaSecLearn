package com.authdemo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        StpUtil.login(username);
        // 角色由 StpInterfaceImpl 从数据库自动加载，无需手动写入
        return Map.of("success", true, "username", username,
                "role", info[1], "roleName", DbUtil.roleName(info[1]),
                "token", StpUtil.getTokenValue());
    }

    @GetMapping("/logout")
    public Map<String, Object> logout() {
        StpUtil.logout();
        return Map.of("success", true, "msg", "已退出");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "username", StpUtil.getLoginIdAsString(),
                "method", "Sa-Token 框架");
    }

    @SaCheckRole("SYS_ADMIN")
    @GetMapping("/system")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "method", "Sa-Token @SaCheckRole(SYS_ADMIN)");
    }

    @SaCheckRole(value = {"SYS_ADMIN", "AUDIT_ADMIN"}, mode = SaMode.OR)
    @GetMapping("/audit")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "method", "Sa-Token @SaCheckRole(OR)");
    }
}
