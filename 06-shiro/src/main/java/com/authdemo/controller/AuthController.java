package com.authdemo.controller;

import com.authdemo.util.DbUtil;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.subject.Subject;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password,
                                     HttpServletResponse response) {
        Subject subject = SecurityUtils.getSubject();
        try {
            subject.login(new UsernamePasswordToken(username, password));
            String[] info = DbUtil.login(username, password);
            return Map.of("success", true, "username", username,
                    "role", info[1], "roleName", DbUtil.roleName(info[1]));
        } catch (AuthenticationException e) {
            response.setStatus(401);
            return Map.of("success", false, "error", "账号或密码错误");
        }
    }

    @GetMapping("/logout")
    public Map<String, Object> logout() {
        SecurityUtils.getSubject().logout();
        return Map.of("success", true, "msg", "已退出");
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        Subject s = SecurityUtils.getSubject();
        return Map.of("success", true, "username", s.getPrincipal(),
                "authenticated", s.isAuthenticated(), "method", "Apache Shiro 框架");
    }

    @GetMapping("/system")
    public Map<String, Object> system() {
        return Map.of("success", true, "resource", "系统管理", "method", "Shiro roles[SYS_ADMIN]");
    }

    @GetMapping("/audit")
    public Map<String, Object> audit() {
        return Map.of("success", true, "resource", "审计查看", "method", "Shiro roles[SYS_ADMIN,AUDIT_ADMIN]");
    }
}
