package com.authdemo.controller;

import com.authdemo.jaas.*;
import com.authdemo.util.DbUtil;
import org.springframework.web.bind.annotation.*;
import javax.security.auth.Subject;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class JaasController {

    static { JaasConfig.install(); }

    /** 用 JAAS LoginContext 认证 */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        try {
            LoginContext ctx = new LoginContext("JaasDemo", new UsernamePasswordCallbackHandler(username, password));
            ctx.login(); // 触发 DbLoginModule.login() + commit()
            Subject subject = ctx.getSubject();
            UserPrincipal user = subject.getPrincipals(UserPrincipal.class).iterator().next();
            return Map.of("success", true, "username", user.getName(), "role", user.getRole(),
                    "roleName", DbUtil.roleName(user.getRole()), "principals",
                    subject.getPrincipals().stream().map(p -> p.getName()).toList());
        } catch (LoginException e) {
            return Map.of("success", false, "error", "JAAS 认证失败：" + e.getMessage());
        }
    }

    /** JAAS 授权：检查 Subject 是否具备指定角色 Principal */
    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam String username, @RequestParam String password,
                                     @RequestParam String requiredRole) {
        try {
            LoginContext ctx = new LoginContext("JaasDemo", new UsernamePasswordCallbackHandler(username, password));
            ctx.login();
            Subject subject = ctx.getSubject();
            boolean ok = subject.getPrincipals(RolePrincipal.class).stream()
                    .anyMatch(p -> p.getName().equals(requiredRole));
            return Map.of("success", ok, "requiredRole", requiredRole, "granted", ok,
                    "method", "JAAS Subject Principal 授权");
        } catch (LoginException e) {
            return Map.of("success", false, "error", "认证失败");
        }
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "JDK 原生 JAAS", "note", "JAAS 通过 LoginContext/Subject 认证授权");
    }
}
