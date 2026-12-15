package com.authdemo.servlet;

import com.authdemo.config.AuthRuleConfig;
import com.authdemo.config.AuthRuleConfig.Rule;
import com.authdemo.util.DbUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 受保护资源：一个 Servlet 映射多个 URL，每个 URL 的权限由配置文件决定。
 * 响应中回显"本次命中的配置规则"，直观看到鉴权来自配置而非硬编码。
 */
@WebServlet(name = "configProfileServlet",
        urlPatterns = {"/api/profile", "/api/admin", "/api/audit", "/api/security"})
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String username = session == null ? null : (String) session.getAttribute("LOGIN_USER");
        String realName = session == null ? null : (String) session.getAttribute("REAL_NAME");
        String role = session == null ? null : (String) session.getAttribute("ROLE_CODE");

        String path = req.getRequestURI().substring(req.getContextPath().length());
        Rule rule = AuthRuleConfig.match(path);
        String required = rule == null ? "DEFAULT_ALLOW"
                : (rule.getRoles().isEmpty() ? "*（仅需登录）" : String.join(",", rule.getRoles()));

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(String.format(
                "{\"success\":true,\"resource\":\"%s\",\"requiredRoles\":\"%s\","
                        + "\"username\":\"%s\",\"realName\":\"%s\",\"role\":\"%s\",\"roleName\":\"%s\","
                        + "\"method\":\"原生 Servlet + 配置文件规则 + @WebServlet/@WebFilter\"}",
                path, required, username, realName, role, DbUtil.roleName(role)));
    }
}
