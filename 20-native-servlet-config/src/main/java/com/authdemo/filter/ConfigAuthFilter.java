package com.authdemo.filter;

import com.authdemo.config.AuthRuleConfig;
import com.authdemo.config.AuthRuleConfig.Rule;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 配置驱动的鉴权过滤器：不通过 @Bean 注册，
 * 而是用 @WebFilter + 启动类 @ServletComponentScan 由 Servlet 容器直接加载。
 */
@WebFilter(filterName = "configAuthFilter", urlPatterns = "/*",
        dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class ConfigAuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // 在这里加载配置文件，过滤器初始化时一次性读取，之后只做内存匹配
        AuthRuleConfig.init();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        String uri = request.getRequestURI();
        String context = request.getContextPath();
        String path = uri.startsWith(context) ? uri.substring(context.length()) : uri;

        // 1) 配置的公开路径直接放行（首页、配置查询接口等）
        if (AuthRuleConfig.isPublic(path)) {
            chain.doFilter(req, resp);
            return;
        }

        // 2) 按配置文件中的最长匹配规则找到该路径的策略
        Rule rule = AuthRuleConfig.match(path);
        if (rule == null) {
            if (AuthRuleConfig.defaultAllow()) {
                chain.doFilter(req, resp);
            } else {
                deny(response, 403, "默认拒绝：路径 " + path + " 未配置允许的角色", null);
            }
            return;
        }

        // 3) 先校验是否登录（Session 是原生 Servlet 规范 API）
        HttpSession session = request.getSession(false);
        Object loginUser = session == null ? null : session.getAttribute("LOGIN_USER");
        if (loginUser == null) {
            deny(response, 401, "未登录，禁止访问 " + path, null);
            return;
        }

        // 4) 再校验配置中该路径要求的角色
        String role = (String) session.getAttribute("ROLE_CODE");
        if (!rule.permits(role)) {
            deny(response, 403, "角色 " + role + " 无权访问 " + path
                    + "，需要 " + (rule.getRoles().isEmpty() ? "任意已登录角色" : rule.getRoles()),
                    rule);
            return;
        }

        chain.doFilter(req, resp);
    }

    private void deny(HttpServletResponse response, int status, String message, Rule rule)
            throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        String required = rule == null ? "" : String.join(",", rule.getRoles());
        response.getWriter().write(String.format(
                "{\"success\":false,\"code\":%d,\"error\":\"%s\",\"requiredRoles\":\"%s\"}",
                status, message, required));
    }

    @Override
    public void destroy() {
    }
}
