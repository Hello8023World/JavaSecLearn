package com.authdemo.controller;

import com.authdemo.security.AuthSecurityManager;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SecurityManagerController {

    private final AuthSecurityManager checker = new AuthSecurityManager();

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        checker.setCurrentRole(info[1]);
        return Map.of("success", true, "username", username, "role", info[1],
                "roleName", DbUtil.roleName(info[1]),
                "note", "SecurityManager 已按角色设置检查策略（JDK17 已废弃，仅演示 Permission 决策逻辑）");
    }

    /** 演示权限检查：不同角色对敏感操作的判定 */
    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam String role) {
        checker.setCurrentRole(role);
        boolean exitAllowed = checker.checkExitAllowed(0);
        boolean exeWriteAllowed = checker.isPermissionAllowed("C:/windows/system32/cmd.exe");
        return Map.of("success", true, "role", role, "exitAllowed", exitAllowed,
                "exeWriteAllowed", exeWriteAllowed, "method", "SecurityManager.checkPermission / checkExit");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "JDK SecurityManager（已废弃，Permission 沙箱演示）",
                "note", "全局安装需 JVM 参数 -Djava.security.manager=allow；本演示仅展示决策逻辑");
    }
}
