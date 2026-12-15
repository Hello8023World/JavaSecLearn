package com.authdemo.controller;

import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password, HttpSession session) {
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

    @GetMapping("/profile")
    public Map<String, Object> profile(HttpSession session) {
        return ok(session, "个人中心");
    }

    @GetMapping("/system")
    public Map<String, Object> system(HttpSession session) {
        String role = (String) session.getAttribute("ROLE_CODE");
        if (!"SYS_ADMIN".equals(role)) return Map.of("success", false, "error", "角色校验失败：仅系统管理员可访问(403)");
        return ok(session, "系统管理");
    }

    @GetMapping("/audit")
    public Map<String, Object> audit(HttpSession session) {
        String role = (String) session.getAttribute("ROLE_CODE");
        if (!"SYS_ADMIN".equals(role) && !"AUDIT_ADMIN".equals(role))
            return Map.of("success", false, "error", "角色校验失败：仅审计/系统管理员可访问(403)");
        return ok(session, "审计查看");
    }

    private Map<String, Object> ok(HttpSession session, String res) {
        return Map.of("success", true,
                "realName", session.getAttribute("REAL_NAME") == null ? "" : session.getAttribute("REAL_NAME"),
                "role", session.getAttribute("ROLE_CODE") == null ? "" : session.getAttribute("ROLE_CODE"),
                "resource", res, "method", "Spring MVC HandlerInterceptor 拦截器");
    }
}
