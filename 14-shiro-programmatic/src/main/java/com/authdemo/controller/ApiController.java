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
public class ApiController {

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password,
                                     HttpServletResponse response) {
        try {
            Subject subject = SecurityUtils.getSubject();
            subject.login(new UsernamePasswordToken(username, password));
            String[] info = DbUtil.login(username, password);
            return Map.of("success", true, "username", username, "role", info[1], "roleName", DbUtil.roleName(info[1]));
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
        return Map.of("success", true, "username", s.getPrincipal(), "authenticated", s.isAuthenticated(),
                "method", "Shiro 编程式 Subject API");
    }

    /** 编程式：手动调用 hasRole 判断，不依赖注解 */
    @GetMapping("/system")
    public Map<String, Object> system(HttpServletResponse response) {
        Subject s = SecurityUtils.getSubject();
        if (!s.hasRole("SYS_ADMIN")) {
            response.setStatus(403);
            return Map.of("success", false, "error", "编程式校验：需要 SYS_ADMIN 角色(403)");
        }
        return Map.of("success", true, "resource", "系统管理", "method", "Subject.hasRole 编程式判断");
    }

    @GetMapping("/audit")
    public Map<String, Object> audit(HttpServletResponse response) {
        Subject s = SecurityUtils.getSubject();
        if (!s.hasRole("SYS_ADMIN") && !s.hasRole("AUDIT_ADMIN")) {
            response.setStatus(403);
            return Map.of("success", false, "error", "编程式校验：需要审计/系统管理员角色(403)");
        }
        return Map.of("success", true, "resource", "审计查看", "method", "Subject.hasRole 编程式判断");
    }
}
