package com.authdemo.controller;

import com.authdemo.annotation.RequireRole;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password, HttpSession session) {
        String[] info = DbUtil.login(username, password);
        if (info == null) return Map.of("success", false, "error", "账号或密码错误");
        session.setAttribute("LOGIN_USER", username);
        session.setAttribute("REAL_NAME", info[0]);
        session.setAttribute("ROLE_CODE", info[1]);
        return Map.of("success", true, "username", username, "realName", info[0],
                "role", info[1], "roleName", DbUtil.roleName(info[1]));
    }

    @GetMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return Map.of("success", true, "msg", "已退出");
    }

    /** 任意已登录用户可访问 */
    @RequireRole
    @GetMapping("/profile")
    public Map<String, Object> profile(HttpSession session) {
        return ok(session, "任意登录用户");
    }

    /** 仅系统管理员可访问 */
    @RequireRole("SYS_ADMIN")
    @GetMapping("/system")
    public Map<String, Object> system(HttpSession session) {
        return ok(session, "系统管理（仅 SYS_ADMIN）");
    }

    /** 仅审计管理员、系统管理员可访问 */
    @RequireRole({"AUDIT_ADMIN", "SYS_ADMIN"})
    @GetMapping("/audit")
    public Map<String, Object> audit(HttpSession session) {
        return ok(session, "审计查看（AUDIT_ADMIN / SYS_ADMIN）");
    }

    private Map<String, Object> ok(HttpSession session, String resource) {
        return Map.of("success", true,
                "realName", session.getAttribute("REAL_NAME") == null ? "" : session.getAttribute("REAL_NAME"),
                "role", session.getAttribute("ROLE_CODE") == null ? "" : session.getAttribute("ROLE_CODE"),
                "resource", resource, "method", "自定义注解 @RequireRole + Spring AOP");
    }
}
